import whisper
import librosa
import numpy as np
import noisereduce as nr
import soundfile as sf
import re
from filler_words import get_filler_words

model = whisper.load_model("base")

def transcribe(file_path: str) -> dict:
    result = model.transcribe(file_path, word_timestamps=True)
    return {
        "text": result["text"],
        "language": result["language"],
        "segments": result["segments"]
    }


def analyze_fillers(text: str, language: str) -> dict:
    all_words = get_filler_words()
    fillers = all_words.get(language, all_words["ru"])
    text_lower = text.lower()
    found = {}
    for word in fillers:
        count = len(re.findall(r'\b' + re.escape(word) + r'\b', text_lower))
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
        pause_start = intervals[i-1][1] / sr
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
        if words[i] == words[i-1] and len(words[i]) > 2:
            repetitions.append(words[i])

    return {
        "count": len(repetitions),
        "words": list(set(repetitions))
    }

def generate_recommendations(fillers: dict, pauses: dict, repetitions: dict) -> list:
    recs = []
    if fillers["total"] > 5:
        top = sorted(fillers["found"].items(), key=lambda x: x[1], reverse=True)[:3]
        words = ", ".join([f'"{w}" ({c} раз)' for w, c in top])
        recs.append(f"Слова-паразиты: чаще всего вы используете {words}. Попробуйте делать паузу вместо них.")
    if pauses["long_pauses_count"] > 3:
        recs.append(f"Обнаружено {pauses['long_pauses_count']} длинных пауз. Работайте над плавностью речи.")
    if repetitions["count"] > 2:
        recs.append(f"Повторы слов: {', '.join(repetitions['words'])}. Старайтесь разнообразить словарный запас.")
    if pauses["silence_duration"] / pauses["total_duration"] > 0.3:
        recs.append("Более 30% записи — тишина. Речь недостаточно насыщена.")
    if not recs:
        recs.append("Речь звучит уверенно! Продолжайте практиковаться.")
    return recs

def full_analyze(file_path: str) -> dict:
    transcription = transcribe(file_path)
    fillers = analyze_fillers(transcription["text"], transcription["language"])
    pauses = analyze_pauses(file_path)
    repetitions = analyze_repetitions(transcription["segments"])
    recommendations = generate_recommendations(fillers, pauses, repetitions)

    return {
        "transcript": transcription["text"],
        "language": transcription["language"],
        "fillers": fillers,
        "pauses": pauses,
        "repetitions": repetitions,
        "recommendations": recommendations
    }
def get_filler_intervals(segments: list, filler_set: set, sr: int) -> list:
    intervals = []
    padding = 0.15
    for seg in segments:
        words = seg.get("words", [])
        for word_info in words:
            word = word_info.get("word", "").strip().lower()
            word = word.strip(".,!?-—\"'")
            if word in filler_set:
                start = max(0, word_info["start"] - padding)
                end = word_info["end"] + padding
                start_sample = int(start * sr)
                end_sample = int(end * sr)
                intervals.append((start_sample, end_sample))
    return intervals

def clean_audio(file_path: str, segments: list) -> str:
    y, sr = librosa.load(file_path, sr=None)

    noise_sample = y[:int(sr * 0.5)] if len(y) > sr * 0.5 else y
    y_clean = nr.reduce_noise(
        y=y,
        sr=sr,
        y_noise=noise_sample,
        prop_decrease=0.6,
        stationary=True
    )

    all_fillers = get_filler_words()
    filler_set = set(all_fillers["ru"] + all_fillers["en"])

    remove_intervals = []
    for seg in segments:
        words = seg.get("words", [])
        for word_info in words:
            word = word_info.get("word", "").strip().lower().strip(".,!?-—\"'")
            if word in filler_set:
                start_sample = int(word_info["start"] * sr)
                end_sample = int(word_info["end"] * sr)
                remove_intervals.append((start_sample, end_sample))

    keep_parts = []
    prev_end = 0

    for start, end in sorted(remove_intervals):
        if start > prev_end:
            keep_parts.append(y_clean[prev_end:start])
        prev_end = end

    if prev_end < len(y_clean):
        keep_parts.append(y_clean[prev_end:])

    y_result = np.concatenate(keep_parts) if keep_parts else y_clean

    max_val = np.max(np.abs(y_result))
    if max_val > 0:
        y_result = y_result / max_val * 0.9

    output_path = file_path.rsplit(".", 1)[0] + "_cleaned.wav"
    sf.write(output_path, y_result, sr)
    return output_path




