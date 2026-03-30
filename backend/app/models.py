from sqlalchemy import Column, String, DateTime, Enum
from app.database import Base
import uuid
import datetime
import enum

class ContentType(enum.Enum):
    PODCAST = "PODCAST"
    ARTICLE = "ARTICLE"
    VIDEO = "VIDEO"

class ContentItem(Base):
    __tablename__ = "content_items"

    id = Column(String, primary_key=True, default=lambda: str(uuid.uuid4()), index=True)
    title = Column(String, nullable=False)
    source_name = Column(String, nullable=False)
    description = Column(String, nullable=True)
    image_url = Column(String, nullable=True)
    audio_url = Column(String, nullable=True)
    video_id = Column(String, nullable=True)
    type = Column(Enum(ContentType), nullable=False)
    flavor = Column(String, nullable=False, index=True) # e.g. "civictech"
    published_at = Column(DateTime, default=datetime.datetime.utcnow)
