#  AI-Powered CCTV Event Summarizer

A multi-service AI surveillance reporting system.

## Architecture

AI Service (YOLOv8) → Spring Boot Backend → Database → AI Narrative → PDF Report

## Tech Stack

### Backend
- Spring Boot
- JPA
- MySQL
- iText PDF

### AI Service
- Python
- Ultralytics YOLOv8
- OpenCV

## How to Run

### Start Backend
cd backend
mvn spring-boot:run

### Start AI Service
cd ai-service
pip install -r requirements.txt
python detector.py
