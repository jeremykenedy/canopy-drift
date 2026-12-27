# Architecture

Canopy Drift uses an Android DreamService, preview activity, local settings activity and settings provider. A native OpenGL ES 2.0 view renders a seeded 3D world. Geometry is generated once per graphics context, uploaded to one vertex buffer and drawn in opaque and translucent passes. The vertex shader evaluates ongoing motion from elapsed time. The fragment shader combines original bark, moss, rock and soil materials with leaf veins, lighting and water. Material images are mapped onto geometry. Clouds and the sky are shaded separately.

The scene contains a 3D forest with branched trunks, roots, ferns and moving canopy leaves. Falling leaves occupy independent positions and rotate as they descend. The river setting adds a moving reflective stream. Seasonal palettes, tree species and lighting continue to use your saved choices.

The renderer requests frames at the selected rate while active. Stopping cancels its frame callback and pauses the GL thread. Resuming preserves the context where supported and pauses the simulation clock for the elapsed inactive period. If Android recreates the context, geometry and shaders are rebuilt. The optional clock is a separate Android overlay, updated once per second.

The app targets API 36 and requires API 23 or later and OpenGL ES 2.0. Display resolution determines the render surface. A 4K display does not establish sustained 4K performance. The app works offline and has no network permission. The separately run installer contacts GitHub when fetching releases.
