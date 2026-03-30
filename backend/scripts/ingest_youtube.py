import sys
import os

# Ensure the backend root is in PYTHONPATH since this script runs from /scripts
sys.path.insert(0, os.path.abspath(os.path.join(os.path.dirname(__file__), '..')))

from datetime import datetime
from app.database import SessionLocal, engine
from app import models
from app.models import ContentType

# Initialize DB
models.Base.metadata.create_all(bind=engine)

# Some hardcoded YouTube videos for MVP demo
YOUTUBE_VIDEOS = [
    {
        "title": "Designing Human-Centered Services",
        "source_name": "US Digital Service",
        "description": "In this talk from the Code for America Summit, experts from the US Digital Service discuss the critical importance of designing federal IT systems around actual user needs.",
        "video_id": "M7lc1UVf-VE", # Standard test video
        "type": ContentType.VIDEO,
        "flavor": "civictech"
    },
    {
        "title": "Open Data Principles Overview",
        "source_name": "Data.gov",
        "description": "How opening government data streams allows civic tech innovators to build better tools for communities.",
        "video_id": "jNQXAC9IVRw", # Youtube test video
        "type": ContentType.VIDEO,
        "flavor": "civictech"
    }
]

def ingest_videos():
    db = SessionLocal()
    inserted = 0

    for video in YOUTUBE_VIDEOS:
        existing = db.query(models.ContentItem).filter(models.ContentItem.video_id == video['video_id']).first()
        if not existing:
            new_item = models.ContentItem(
                title=video['title'],
                source_name=video['source_name'],
                description=video['description'],
                image_url=f"https://img.youtube.com/vi/{video['video_id']}/hqdefault.jpg",
                video_id=video['video_id'],
                type=video['type'],
                flavor=video['flavor'],
                published_at=datetime.utcnow()
            )
            db.add(new_item)
            inserted += 1

    db.commit()
    db.close()
    print(f"Inserted {inserted} new YouTube videos into the MVP database.\n")

if __name__ == "__main__":
    ingest_videos()
