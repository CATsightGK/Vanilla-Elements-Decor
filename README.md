# Vanilla Elements Decor · 原版元素装饰

Vanilla Elements Decor adds decorative blocks for Minecraft 1.20.1 with Forge.

- Painted white bricks, slabs, and stairs
- Beehive Planks and Chiseled Bookshelf Planks in 11 vanilla wood styles
- Oak Lectern Railings that automatically form corners, including adjacent turns
- A Conversion Table that processes materials with reusable blueprints and supports optional JEI recipe browsing

右击转换台，在箭头上方放入图纸，左槽放入材料，点击齿轮开始加工。纸与蜂箱、雕纹书架或讲台分别合成对应图纸。机器支持对应配方的逆向转换。[转换台说明](转换台说明.md)

## Build

Install Java 17 and run the Gradle wrapper from the repository root.

```sh
./gradlew build
```

On Windows, run `gradlew.bat build`. The built mod is saved to `build/libs/`.

## Credits

The Conversion Table uses textures derived from Create for Minecraft 1.20.1. See the [third-party notice](THIRD_PARTY_NOTICES.md) for attribution and the license of the referenced assets.
