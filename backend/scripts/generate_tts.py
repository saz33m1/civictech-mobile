import sys
import os
import uuid
from datetime import datetime

# Ensure the backend root is in PYTHONPATH since this script runs from /scripts
sys.path.insert(0, os.path.abspath(os.path.join(os.path.dirname(__file__), '..')))

from app.database import SessionLocal, engine
from app import models
from app.models import ContentType

# Initialize DB
models.Base.metadata.create_all(bind=engine)

def mock_tts_generation(article_title: str, text: str) -> str:
    """
    Mock pipeline representing:
    1. Send text to Google Cloud TTS (Neural2)
    2. Save resulting audio buffer.
    3. Upload to Google Cloud Storage (GCS).
    4. Return public GCS URL.
    """
    print(f"Generating TTS Audio for: '{article_title}'")
    print(f"Using Voice: en-US-Neural2-J")
    print("Uploading to GCS... done.")
    
    # Return a dummy public audio URL (a real mp3 for testing exo player)
    return "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3"

def ingest_articles():
    db = SessionLocal()
    
    articles = [
        {
            "title": "State of GovTech 2026",
            "source_name": "StateScoop",
            "description": "An analysis of how local governments are utilizing AI to modernize outdated legacy mainframe systems.",
            "text": "Full article text goes here...",
            "flavor": "civictech"
        }
    ]
    
    inserted = 0
    for article in articles:
        # Check if we already did it
        existing = db.query(models.ContentItem).filter(models.ContentItem.title == article['title']).first()
        if not existing:
            # Trigger TTS Pipeline
            audio_url = mock_tts_generation(article['title'], article['text'])
            
            new_item = models.ContentItem(
                title=article['title'],
                source_name=article['source_name'],
                description=article['description'],
                audio_url=audio_url,
                type=ContentType.ARTICLE,
                flavor=article['flavor'],
                published_at=datetime.utcnow()
            )
            db.add(new_item)
            inserted += 1

    db.commit()
    db.close()
    print(f"Generated TTS and inserted {inserted} new Articles into the MVP database.\n")

if __name__ == "__main__":
    ingest_articles()
