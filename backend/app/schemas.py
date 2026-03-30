from pydantic import BaseModel, Field, model_serializer
from typing import Optional, List
from datetime import datetime
from enum import Enum

class ContentType(str, Enum):
    PODCAST = "PODCAST"
    ARTICLE = "ARTICLE"
    VIDEO = "VIDEO"

class ContentItemResponse(BaseModel):
    id: str
    title: str
    description: Optional[str] = ""
    source_name: str
    image_url: Optional[str] = None
    audio_url: Optional[str] = None
    video_id: Optional[str] = None
    type: ContentType
    flavor: str
    published_at: datetime

    class Config:
        from_attributes = True

    @model_serializer
    def serialize_model(self):
        """Serialize to match the Kotlin ContentItem @Serializable model exactly."""
        # Convert published_at to epoch milliseconds for Kotlin Long
        pub_millis = int(self.published_at.timestamp() * 1000) if self.published_at else 0
        
        return {
            "id": self.id,
            "title": self.title,
            "description": self.description or "",
            "sourceId": self.flavor,  # Use flavor as sourceId for now
            "sourceName": self.source_name,
            "type": self.type.value.lower(),  # Must match Kotlin @SerialName ("podcast", "article", "video")
            "audioUrl": self.audio_url,
            "videoId": self.video_id,
            "originalUrl": None,
            "imageUrl": self.image_url,
            "durationSeconds": None,
            "publishedAt": pub_millis,
            "summary": None,
            "topics": [],
            "relevanceScore": 0.0,
        }
