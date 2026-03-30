import sys
import os

# Ensure the backend root is in PYTHONPATH since this script runs from /scripts
sys.path.insert(0, os.path.abspath(os.path.join(os.path.dirname(__file__), '..')))

import feedparser
from datetime import datetime
from app.database import SessionLocal, engine
from app import models
from app.models import ContentType

# Initialize DB
models.Base.metadata.create_all(bind=engine)

# Some popular relevant tech/government podcasts
RSS_FEEDS = [
    {
        "url": "https://feeds.buzzsprout.com/111867.rss", # "Civic Tech Chat" (Placeholder/Real)
        "source_name": "Civic Tech Chat",
        "flavor": "civictech"
    },
    {
        "url": "https://feeds.megaphone.fm/WFOP7920367207", # Generic US Politics / Tech (Placeholder)
        "source_name": "FedScoop Daily",
        "flavor": "civictech"
    }
]

def ingest_feed(feed_info):
    db = SessionLocal()
    print(f"Fetching RSS feed: {feed_info['url']}")
    feed = feedparser.parse(feed_info['url'])
    
    source_name = feed_info.get('source_name', feed.feed.get('title', 'Unknown Source'))
    print(f"Parsed Source: {source_name}. Found {len(feed.entries)} entries.")
    
    inserted = 0
    for entry in feed.entries[:10]: # Limit to top 10 for MVP local ingest
        
        # Audio extraction
        audio_url = None
        if hasattr(entry, 'enclosures') and len(entry.enclosures) > 0:
            audio_url = entry.enclosures[0].href
        
        # Image extraction (fallback to feed image)
        image_url = None
        if hasattr(feed.feed, 'image') and hasattr(feed.feed.image, 'href'):
            image_url = feed.feed.image.href
        if hasattr(entry, 'image') and hasattr(entry.image, 'href'):
            image_url = entry.image.href
            
        published_date = datetime.utcnow()
        if hasattr(entry, 'published_parsed') and entry.published_parsed:
            published_date = datetime(*entry.published_parsed[:6])

        # Over-write if exists by URL
        existing = db.query(models.ContentItem).filter(models.ContentItem.audio_url == audio_url).first()
        if not existing and audio_url:
            new_item = models.ContentItem(
                title=entry.title,
                source_name=source_name,
                description=entry.get('summary', ''),
                image_url=image_url,
                audio_url=audio_url,
                type=ContentType.PODCAST,
                flavor=feed_info['flavor'],
                published_at=published_date
            )
            db.add(new_item)
            inserted += 1

    db.commit()
    db.close()
    print(f"Inserted {inserted} new items for {source_name}\n")

if __name__ == "__main__":
    for feed in RSS_FEEDS:
        ingest_feed(feed)
