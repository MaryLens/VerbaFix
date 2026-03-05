from fastapi import FastAPI, HTTPException
from pydantic import BaseModel
from analyzer import full_analyze, clean_audio, transcribe

app = FastAPI()

class AnalyzeRequest(BaseModel):
    file_path: str

@app.post("/analyze")
def analyze(request: AnalyzeRequest):
    try:
        result = full_analyze(request.file_path)
        return result
    except Exception as e:
        import traceback
        traceback.print_exc()
        raise HTTPException(status_code=500, detail=str(e))

@app.post("/clean")
def clean(request: AnalyzeRequest):
    try:
        transcription = transcribe(request.file_path)
        output_path = clean_audio(request.file_path, transcription["segments"])
        return {"cleaned_path": output_path}
    except Exception as e:
        import traceback
        traceback.print_exc()
        raise HTTPException(status_code=500, detail=str(e))

@app.get("/health")
def health():
    return {"status": "ok"}
