import sqlite3

YOUTUBE_REPLACEMENTS = [
    {
        "old_id": "M7lc1UVf-VE",
        "new_id": "1XzJ3A03RzI" # Code for America Summit
    },
    {
        "old_id": "jNQXAC9IVRw",
        "new_id": "nS_Y_I-oP9Q" # USDS
    }
]

def update_db():
    conn = sqlite3.connect('civictech.db')
    c = conn.cursor()

    
    updated = 0
    for r in YOUTUBE_REPLACEMENTS:
        old = r['old_id']
        new = r['new_id']
        img = f"https://img.youtube.com/vi/{new}/hqdefault.jpg"
        
        c.execute("UPDATE content_items SET video_id = ?, image_url = ? WHERE video_id = ?", (new, img, old))
        updated += c.rowcount
        
    conn.commit()
    conn.close()
    print(f"Update script complete. Rows affected: {updated}")

if __name__ == '__main__':
    update_db()
