# 3D Ray Tracer Engine (Java)

A highly optimized, feature-rich 3D Ray Tracer built from scratch in Java as part of the Computer Graphics course. The engine supports complex geometric shapes, advanced lighting models, reflections, refractions, multi-threading, external scene parsing, and cutting-edge algorithmic optimizations like Adaptive Super-Sampling.

---

## 🚀 Key Features & Architectural Highlights

The project was built adhering strictly to enterprise software engineering principles such as **Single Responsibility Principle (SRP)**, **Don't Repeat Yourself (DRY)**, **Open/Closed Principle (OCP)**, and **Responsibility-Driven Design (RDD)**.

### 📂 Scene Parsing & Data Management
* **XML Scene Parser:** Complete decoupling of scene configuration from the codebase. The engine parses external XML files to dynamically build the environment, load geometries, apply lighting, and configure ambient settings without hardcoding data.
* **Interface-Driven Architecture:** The `parsing` module is highly organized, utilizing dedicated `ParsersInterfaces` and specialized sub-parsers (`Geometries`, `Lights`) to ensure the system is easily extensible for future data formats.

### 🌓 Core Graphic Capabilities
* **Geometries:** Spheres, Triangles, and N-sided Polygons.
* **Lighting Models:** Multi-source illumination including Ambient Light, Directional Light (e.g., sun/moonlight), Point Lights, and Spotlights with attenuation factors ($k_l, k_q$).
* **Advanced Shading:** Phong Reflection Model supporting diffuse, specular, shininess, reflection (mirrors), and refraction (transparent materials like glass).

### 📸 Mini-Project 1: Advanced Optics & Sampling
* **Anti-Aliasing (AA):** Eliminates jagged edges along diagonal lines by casting a beam of rays through each pixel instead of a single center ray.
* **Depth of Field (DoF):** Simulates realistic cinematic blur (lens aperture effect) by sampling points across a virtual lens area and focusing them on a designated focal plane.
* **The Unified `Blackboard` Engine (SRP/DRY):** Instead of nesting hardcoded loops inside the camera, a generic 2D mathematical grid utility (`Blackboard`) was decoupled to generate sampling offsets. This single engine seamlessly serves both the pixel plane (AA) and the aperture lens (DoF).
* **Jittered Sampling:** Stratified random perturbation inside grid cells to break artificial, geometric sampling patterns, replacing them with natural, realistic gradients.
* **Zero Overhead Optimization:** Fully backward-compatible architecture; when AA and DoF are disabled, the engine bypasses list and grid allocations entirely, maintaining zero overhead.

### ⚡ Mini-Project 2: Performance, Scalability & Acceleration
* **Multi-Threading (MT):** Leverages multi-core processors using two configurable paradigms: Java's native Parallel Streams and custom Raw Threads synchronized via a central atomic `PixelManager`.
* **Lock Contention Resolution:** Diagnosed and mitigated a severe performance bottleneck caused by thread synchronization inside `java.util.Random`. Replacing it with `ThreadLocalRandom` unlocked true lock-free concurrent execution, accelerating render speeds exponentially.
* **Adaptive Super-Sampling (ASS):** A smart, recursive grid subdivision algorithm. Instead of blindly casting 81+ rays per pixel, the engine checks the 4 corner vertices. If the contrast is uniform, it halts early. It dives deeper and fires more rays **only** along sharp object boundaries and high-contrast edges.
* **Behavior Injection via Functional Programming (Lambdas):** The recursive ASS algorithm is completely agnostic to the optical effect. By injecting behavior via Java 8 `BiFunction` lambdas, the same mathematical recursion class handles both pixel-space subdivision (AA) and lens-space subdivision (DoF) without a single line of code duplication.
* **Vertex Memoization:** The recursive subdivision passes previously calculated vertex colors down the stack, completely preventing duplicate ray casts on shared vertices.

---

## 📊 Performance Showcase & Benchmarks

The engine features high-complexity stress-test scenes with **1000+ geometries**, overlapping reflections, transparent spheres, and complex lighting to demonstrate the compound effect of our optimizations.

| Rendering Configuration | Optimization Type | Relative Speedup | Description |
| :--- | :--- | :--- | :--- |
| **No MT, No ASS** | Baseline | $1\times$ | Cinematic AA/DoF rendering on a single thread. Highly intensive. |
| **With MT, No ASS** | Hardware Only | $\sim 4\times - 8\times$ | Dramatically faster by utilizing all available CPU cores via `PixelManager`. |
| **No MT, With ASS** | Algorithmic Only | $\sim 5\times - 10\times$ | Massive speedup by omitting redundant rays on flat backgrounds/surfaces. |
| **With MT, With ASS** | **Combined (Ultimate)** | **Exponential** | The gold standard. ASS minimizes the total workload, and MT processes it concurrently. |

---

## 📁 Package Structure Overview

```text
src/
│
├── primitives/          # Basic math structures: Point, Vector, Ray, Color, Blackboard
├── geometries/          # Geometric shapes & BVH/Composite structures
├── lighting/            # Light sources: Ambient, Point, Spot, Directional
├── parsing/             # Extensible XML Scene Parser, interfaces, and utilities
│   ├── Geometries/
│   ├── Lights/
│   ├── ParsersInterfaces/
│   └── Utils/
├── scene/               # Scene composition and background settings
├── renderer/            # Core rendering loop, ImageWriter, PixelManager, AdaptiveSuperSampling
└── unittests/           # Comprehensive JUnit test suite for verification and benchmarks
