# Configuration

Open Canopy Drift from the TV launcher. Choices are saved on this TV and apply the next time Preview or the screensaver starts. The original scene controls retain Random and the master randomization choice. The new appearance controls use explicit values.

| Setting | Choices | Default |
| --- | --- | --- |
| Tree species | Maple, oak, birch, random | Maple |
| Season | Spring, summer, autumn, winter, random | Autumn |
| Falling leaves | Few, handful, many, ton, schools, random | Handful |
| Wind | Calm, breeze, windy, gusts, random | Breeze |
| Direction | Left, variable, right, random | Variable |
| Environment | Forest, riverside, clearing, random | Forest |
| Lighting | Day, dusk, night, random | Day |
| Travel through the forest | On, off | On |
| Leaf size | Small, natural, large | Natural |
| Canopy sway | Low, natural, high | Natural |
| Sunlight shafts | Off, natural, high | Natural |
| Distance haze | Low, natural, high | Natural |
| Scene brightness | Low, natural, high | Natural |
| Camera travel | Off, natural, high | Natural |
| Water ripples | Low, natural, high | Natural |
| Frame rate | 15, 24, 30, 60 fps | 24 fps |
| Clock | On, off | Off |
| Randomize original scene selections on start | On, off | Off |

The frame rate is a requested ceiling. Actual frame delivery depends on the TV. Choose 15 or 24 fps when the device is under load. Camera Off fixes the viewpoint while the scene continues to animate.

The existing `rotate_scenes` switch now enables smooth travel through the forest. It keeps the selected environment instead of switching compositions abruptly every 90 seconds. Setting it Off fixes the camera. The separate Camera travel control adjusts the movement amount when enabled.

## Host settings provider

The authority is `com.jeremykenedy.canopydrift.settings`. The `schema` URI returns keys, labels, types, defaults, choices and Random support. The `settings` URI returns saved values. Update with `key` and `value` columns. Unsupported keys and values are rejected. The provider works locally and does not contact a server.
