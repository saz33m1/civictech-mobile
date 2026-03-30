# CivicTechToday — Full USWDS UI Mockup Gallery

Before we close out the mobile UI phase permanently and shift to the backend, here is the complete visual blueprint encompassing all six primary screens of the application. 

Every screen has been generated with strict adherence to **U.S. Web Design System (USWDS)** guidelines, focusing on high-contrast accessibility (`Blue 60v`, `Ink`), strong headline hierarchies, and formal tight radii.

> [!NOTE]
> Please review the suite below. If the visual direction and layout of these screens meet your expectations, we will consider the frontend structural design locked and proceed to building out the FastAPI backend to supply the real data.

---

![Home Screen Mockup](./mockups/home_screen.png)

![Browse Screen Mockup](./mockups/browse_screen.png)

![Audio Player Mockup](./mockups/audio_player.png)

![Video Player Mockup](./mockups/video_player.png)

![Queue Screen Mockup](./mockups/queue_screen.png)

![Settings Screen Mockup](./mockups/settings_screen.png)

---

### Core Navigation Loop
1. **Home:** The "This Week's Briefing" landing page highlighting the most recent curated episodes.
2. **Browse:** Categorical exploration segmenting content via square USWDS tab indicators (Podcasts, Articles, Videos).
3. **Queue:** Overview of what the background Audio Player service is staging to play next.
4. **Settings:** Standard toggle preferences mapping to local application state.

### The Media Players
5. **Audio Player:** Optimized for scannability during background/transit use. Features large interaction targets and 15s skip clusters.
6. **Video Player:** Embedded YouTube playback with separated metadata parsing mimicking a clean, distraction-free reading mode.
