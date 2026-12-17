# Development Notes

## Project targets

- Minecraft Java Edition 1.21.8
- Fabric Loader
- Java 21
- Yarn mappings: 1.21.8+build.1
- ReGlass 1.1.0 (Fabric / Minecraft 1.21.8)

## ReGlass integration

ReGlass source confirms these 1.21.x API classes:

- `restudio.reglass.client.api.ReGlassApi`
- `restudio.reglass.client.api.WidgetStyle`
- `restudio.reglass.client.LiquidGlassUniforms`

Panel rendering uses `ReGlassApi.create(DrawContext)`, `dimensions(...)`, `cornerRadius(...)`, `style(...)`, and `render()`. The screen requests the blur pass through `LiquidGlassUniforms.get().tryApplyBlur(context)`.

Gradle dependency:
`maven.modrinth:HIPflu7N:GYZBkJmd`

## Minecraft 1.21.8 mapping note

Yarn 1.21.8 names the hurt-camera method `GameRenderer.tiltViewWhenHurt(MatrixStack, float)`. NoHurtCam injects at the head of that method and cancels it only while its module is enabled.

## Workflow for incoming logs

When a run fails, attach:
- IntelliJ Build / Gradle output, or
- `.minecraft/logs/latest.log`, or
- the full crash report from `.minecraft/crash-reports/`.

Include the first relevant `Caused by:` block and the full stack trace. Update this file with confirmed API or environment discoveries after each fix.
