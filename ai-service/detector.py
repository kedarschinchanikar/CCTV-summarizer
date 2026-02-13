print("🚀 Detector started")

from ultralytics import YOLO
import cv2
import requests
import datetime
import time
from collections import defaultdict

EVENT_API = "http://localhost:8080/api/events"
VIDEO_ID = 1
EVENT_COOLDOWN_SECONDS = 5

last_event_time = defaultdict(float)

model = YOLO("yolov8n.pt")

cap = cv2.VideoCapture("sample.mp4")

if not cap.isOpened():
    print("❌ Could not open video file")
    exit()
else:
    print("✅ Video loaded successfully")

while cap.isOpened():
    ret, frame = cap.read()
    if not ret:
        break

    print("Processing frame...")

    results = model(frame)

    for r in results:
        for box in r.boxes:
            cls = int(box.cls[0])
            label = model.names[cls]

            if label == "person":
                print("👤 Person detected")

                key = f"{VIDEO_ID}_PERSON"
                now = time.time()

                if now - last_event_time[key] < EVENT_COOLDOWN_SECONDS:
                    continue

                payload = {
                    "videoId": VIDEO_ID,
                    "eventType": "PERSON",
                    "confidence": float(box.conf[0]),
                    "timestamp": datetime.datetime.now().isoformat()
                }

                try:
                    res = requests.post(EVENT_API, json=payload, timeout=5)
                    print("Response:", res.status_code)
                    last_event_time[key] = now
                except Exception as e:
                    print("Failed to send event:", e)

cap.release()
print("🎯 Video processing completed")
