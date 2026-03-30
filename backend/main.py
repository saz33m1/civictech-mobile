from fastapi import FastAPI, Depends, HTTPException, Query
from sqlalchemy.orm import Session
from typing import List

from app import models, schemas
from app.database import engine, get_db

# Create the DB tables (use Alembic for production migration)
models.Base.metadata.create_all(bind=engine)

app = FastAPI(title="CivicTechToday Audio Aggregator Backend")

@app.get("/")
def read_root():
    return {"status": "ok", "message": "CivicTech Backend API v1"}

@app.get("/api/v1/{flavor}/feed", response_model=List[schemas.ContentItemResponse])
def get_feed(flavor: str, db: Session = Depends(get_db), limit: int = 50):
    """
    Returns the most recent audio content for the specfic client-app flavor.
    e.g. flavor = 'civictech'
    """
    # Fetch content items from database, descending by publish date
    items = db.query(models.ContentItem)\
              .filter(models.ContentItem.flavor == flavor)\
              .order_by(models.ContentItem.published_at.desc())\
              .limit(limit)\
              .all()
    
    return items
