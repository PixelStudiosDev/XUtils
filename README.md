# XUtils

[![JitPack](https://jitpack.io/v/dev.pixelstudios/xutils.svg)](https://jitpack.io/#dev.pixelstudios/xutils)

Small utility library for Spigot plugins.

[Javadocs](https://javadoc.jitpack.io/dev/pixelstudios/xutils/latest/javadoc/)

## Requirements

- Spigot / Paper 1.8.8+
- Java 21+

## Gradle

```gradle
repositories {
    maven { url = 'https://jitpack.io' }
}

dependencies {
    implementation 'dev.pixelstudios:XUtils:2.0.0'
}
```

Initialize the library in your plugin's `onEnable()` method:

```java
XUtils.init(this);
```
