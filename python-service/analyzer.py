import os
import re
import json

import librosa
import noisereduce as nr
import numpy as np
import soundfile as sf
import whisper_timestamped as whisper
from dotenv import load_dotenv
from groq import Groq

from filler_words import get_filler_words

model = whisper.load_model("base")


def transcribe(file_path: str) -> dict:
    print("Loading audio...")
    audio = whisper.load_audio(file_path)
    result = whisper.transcribe(
        model,
        audio,
        language=None,
        detect_disfluencies=True,
        compute_word_confidence=True
    )
    print("Transcription finished")
    return {
        "text": result["text"],
        "language": result["language"],
        "segments": result["segments"]
    }


def analyze_fillers(text: str, language: str) -> dict:
    all_words = get_filler_words()
    fillers_ru = all_words.get("ru", [])
    fillers_en = all_words.get("en", [])
    fillers = fillers_ru + fillers_en if language == "ru" else fillers_en + fillers_ru

    text_lower = text.lower()
    found = {}
    for word in fillers:
        pattern = r'(?<!\w)' + re.escape(word) + r'(?!\w)'
        count = len(re.findall(pattern, text_lower))
        if count > 0:
            found[word] = count

    return {"found": found, "total": sum(found.values())}


def analyze_pauses(file_path: str) -> dict:
    y, sr = librosa.load(file_path)
    intervals = librosa.effects.split(y, top_db=30)

    duration = librosa.get_duration(y=y, sr=sr)
    speech_duration = sum((end - start) / sr for start, end in intervals)
    silence_duration = duration - speech_duration

    pauses = []
    for i in range(1, len(intervals)):
        pause_start = intervals[i - 1][1] / sr
        pause_end = intervals[i][0] / sr
        pause_len = pause_end - pause_start
        if pause_len > 0.5:
            pauses.append(round(pause_len, 2))

    return {
        "total_duration": round(duration, 2),
        "speech_duration": round(speech_duration, 2),
        "silence_duration": round(silence_duration, 2),
        "long_pauses_count": len(pauses),
        "long_pauses": pauses
    }


def analyze_repetitions(segments: list) -> dict:
    words = []
    for seg in segments:
        words.extend(seg["text"].lower().split())

    repetitions = []
    for i in range(1, len(words)):
        if words[i] == words[i - 1] and len(words[i]) > 2:
            repetitions.append(words[i])

    return {
        "count": len(repetitions),
        "words": list(set(repetitions))
    }


load_dotenv()
groq_client = Groq(api_key=os.getenv("GROQ_API_KEY"))

def generate_recommendations(fillers: dict, pauses: dict, repetitions: dict, language: str, transcript: str = "") -> list:
    top_fillers = sorted(fillers["found"].items(), key=lambda x: x[1], reverse=True)[:5]
    fillers_str = ", ".join([f'"{w}" ({c} times)' for w, c in top_fillers]) if top_fillers else "none"
    silence_pct = round(pauses["silence_duration"] / pauses["total_duration"] * 100) if pauses["total_duration"] > 0 else 0
    lang_instruction = "Answer in Russian." if language == "ru" else "Answer in English."

    prompt = f"""You are a professional speech coach. Analyze speech data and give 4-5 recommendations.

    Speech statistics:
    - Filler words: {fillers["total"]} total. Most frequent: {fillers_str}
    - Long pauses (>0.5s): {pauses["long_pauses_count"]}
    - Silence: {silence_pct}% of recording
    - Repetitions: {repetitions["count"]} ({', '.join(repetitions['words'][:5]) if repetitions['words'] else 'none'})
    - Duration: {pauses["total_duration"]}s total, {pauses["speech_duration"]}s speech
    
    Transcript:
    \"\"\"{transcript[:1000]}\"\"\"
    
    IMPORTANT RULES:
    - If statistics are good (few fillers, few pauses) — start with genuine praise and encouragement
    - Be specific — mention actual filler words the person uses
    - Give 1-2 recommendations specifically about wording/phrasing based on the transcript text
    - Be constructive and motivating, not just critical
    - Keep each recommendation to 1-2 sentences
    - {lang_instruction}
    
    Return ONLY a JSON array of strings. Example: ["rec1", "rec2"]"""

    try:
        response = groq_client.chat.completions.create(
            model="llama-3.3-70b-versatile",
            messages=[{"role": "user", "content": prompt}],
            temperature=0.7,
            max_tokens=500
        )
        content = response.choices[0].message.content.strip()
        print(f"[GROQ RAW]: {content}")
        content = content.replace("```json", "").replace("```", "").strip()
        match = re.search(r'\[.*?\]', content, re.DOTALL)
        if match:
            return json.loads(match.group())
        return json.loads(content)
    except Exception as e:
        print(f"[GROQ ERROR]: {type(e).__name__}: {e}")
        return _fallback_recommendations(fillers, pauses, repetitions, language)


def _fallback_recommendations(fillers, pauses, repetitions, language) -> list:
    recs = []
    is_ru = language == "ru"
    if fillers["total"] > 5:
        top = sorted(fillers["found"].items(), key=lambda x: x[1], reverse=True)[:3]
        words = ", ".join([f'"{w}"' for w, _ in top])
        recs.append(f'Try to avoid filler words: {words}' if not is_ru
                    else f'Старайтесь избегать слов-паразитов: {words}')
    if pauses["long_pauses_count"] > 3:
        recs.append(f'You have {pauses["long_pauses_count"]} long pauses — practice smoother transitions' if not is_ru
                    else f'Обнаружено {pauses["long_pauses_count"]} длинных пауз — работайте над плавностью речи')
    if repetitions["count"] > 2:
        recs.append(f'Repeated words: {", ".join(repetitions["words"][:3])}' if not is_ru
                    else f'Повторяющиеся слова: {", ".join(repetitions["words"][:3])}')
    if not recs:
        recs.append("Your speech sounds confident! Keep practicing." if not is_ru
                    else "Речь звучит уверенно! Продолжайте практиковаться.")
    return recs


def full_analyze(file_path: str) -> dict:
    transcription = transcribe(file_path)
    fillers = analyze_fillers(transcription["text"], transcription["language"])
    pauses = analyze_pauses(file_path)
    repetitions = analyze_repetitions(transcription["segments"])
    recommendations = generate_recommendations(
        fillers, pauses, repetitions,
        transcription["language"],
        transcription["text"]
    )
    return {
        "transcript": transcription["text"],
        "language": transcription["language"],
        "fillers": fillers,
        "pauses": pauses,
        "repetitions": repetitions,
        "recommendations": recommendations,
        "segments": transcription["segments"]
    }


def clean_audio(file_path: str, segments: list) -> str:
    y, sr = librosa.load(file_path, sr=None)

    hesitation_intervals = find_hesitations(segments, y, sr)

    noise_sample = y[:int(sr * 0.5)] if len(y) > sr * 0.5 else y
    y_clean = nr.reduce_noise(y=y, sr=sr, y_noise=noise_sample,
                              prop_decrease=0.6, stationary=True)

    all_fillers = get_filler_words()
    filler_set = set(all_fillers["ru"] + all_fillers["en"])
    remove_intervals = []

    for seg in segments:
        for word_info in seg.get("words", []):
            word = word_info.get("text", "").strip().lower().strip(".,!?-—\"' ")
            if word in filler_set:
                start_sample = int(word_info["start"] * sr)
                actual_end = find_actual_end(y_clean, sr, word_info["end"])
                end_sample = min(int(actual_end * sr), len(y_clean))
                remove_intervals.append((start_sample, end_sample))
            elif word == "[*]":
                start_sample = int(word_info["start"] * sr)
                real_end = find_sound_end(y_clean, sr, word_info["end"])
                end_sample = min(int(real_end * sr), len(y_clean))
                remove_intervals.append((start_sample, end_sample))

    print(f"Hesitations found: {len(hesitation_intervals)}")
    for h in hesitation_intervals:
        print(f"  {h[0] / sr:.2f}s — {h[1] / sr:.2f}s")

    remove_intervals.extend(hesitation_intervals)
    print(f"Total remove intervals: {len(remove_intervals)}")
    for r in sorted(remove_intervals):
        print(f"  {r[0] / sr:.2f}s — {r[1] / sr:.2f}s")

    merged = []
    for start, end in sorted(remove_intervals):
        if merged and start <= merged[-1][1]:
            merged[-1] = (merged[-1][0], max(merged[-1][1], end))
        else:
            merged.append((start, end))

    keep_parts = []
    prev_end = 0
    for start, end in merged:
        if start > prev_end:
            keep_parts.append(y_clean[prev_end:start])
        prev_end = end
    if prev_end < len(y_clean):
        keep_parts.append(y_clean[prev_end:])

    y_result = keep_parts[0] if keep_parts else y_clean
    for part in keep_parts[1:]:
        y_result = smooth_join(y_result, part, sr)

    max_val = np.max(np.abs(y_result))
    if max_val > 0:
        y_result = y_result / max_val * 0.9

    output_path = file_path.rsplit(".", 1)[0] + "_cleaned.wav"
    sf.write(output_path, y_result, sr)
    return output_path


def find_hesitations(segments: list, y: np.ndarray, sr: int) -> list:
    intervals = []

    speech_intervals = librosa.effects.split(y, top_db=30)

    print(f"Speech intervals from librosa: {len(speech_intervals)}")

    if len(speech_intervals) > 0:
        first_start = speech_intervals[0][0]
        if first_start > int(0.1 * sr):
            chunk = y[:first_start]
            rms = np.sqrt(np.mean(chunk ** 2))
            print(f"Start gap: 0.00s — {first_start / sr:.2f}s, rms={rms:.4f}", end="")
            if rms > 0.0005:
                print(" → SOUND at start (removing)")
                intervals.append((0, first_start))
            else:
                print(" → silence at start, keep")

    for i in range(1, len(speech_intervals)):
        pause_start = speech_intervals[i - 1][1]
        pause_end = speech_intervals[i][0]
        pause_len = (pause_end - pause_start) / sr

        if pause_len < 0.15:
            continue

        chunk = y[pause_start:pause_end]
        rms = np.sqrt(np.mean(chunk ** 2))

        print(f"Gap {i}: {pause_start / sr:.2f}s — {pause_end / sr:.2f}s = {pause_len:.2f}s, rms={rms:.4f}", end="")

        if rms > 0.0005:
            print(" → SOUND (removing)")
            intervals.append((pause_start, pause_end))
        elif pause_len > 0.7:
            keep_until = pause_start + int(0.25 * sr)
            print(f" → LONG SILENCE (trimming to 0.25s)")
            intervals.append((keep_until, pause_end))
        else:
            print(" → short silence, keep")

    return intervals


def find_actual_end(y: np.ndarray, sr: int, whisper_end: float, max_extra: float = 0.4) -> float:
    start_sample = int(whisper_end * sr)
    end_sample = min(int((whisper_end + max_extra) * sr), len(y))

    if start_sample >= len(y):
        return whisper_end

    chunk = y[start_sample:end_sample]
    if len(chunk) == 0:
        return whisper_end

    frame_size = int(0.03 * sr)
    for i in range(0, len(chunk) - frame_size, frame_size):
        frame_energy = np.sqrt(np.mean(chunk[i:i + frame_size] ** 2))
        if frame_energy < 0.01:
            return whisper_end + (i / sr)

    return whisper_end + max_extra


def smooth_join(a, b, sr, fade=0.01):
    fade_len = int(sr * fade)

    if len(a) < fade_len or len(b) < fade_len:
        return np.concatenate([a, b])

    fade_out = np.linspace(1, 0, fade_len)
    fade_in = np.linspace(0, 1, fade_len)

    a[-fade_len:] *= fade_out
    b[:fade_len] *= fade_in

    return np.concatenate([a[:-fade_len], a[-fade_len:] + b[:fade_len], b[fade_len:]])

def find_sound_end(y: np.ndarray, sr: int, whisper_end: float, look_back: float = 0.15) -> float:
    end_s = int(whisper_end * sr)
    start_s = max(0, int((whisper_end - look_back) * sr))

    chunk = y[start_s:end_s]
    frame_size = int(0.02 * sr)  # 20мс окна

    for i in range(len(chunk) - frame_size, 0, -frame_size):
        frame_energy = np.sqrt(np.mean(chunk[i:i + frame_size] ** 2))
        if frame_energy > 0.005:  # нашли звук
            return (start_s + i + frame_size) / sr

    return whisper_end - look_back
