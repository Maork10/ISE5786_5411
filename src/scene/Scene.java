package scene;

import geometries.impl.Geometries;
import java.util.List;
import lighting.AmbientLight;
import lighting.LightSource;
import primitives.Color;

/**
 * Represents a 3D scene containing geometries, lighting, and background color.
 * This class is designed as a Passive Data Structure (PDS), meaning its fields
 * are public for easy access by the rendering engine.
 * It uses a builder-like pattern via chaining setters for easy initialization.
 */
public class Scene {

    /**
     * The name of the scene
     */
    public final String name;

    /**
     * The background color of the scene. Defaults to strictly black.
     */
    public Color background = Color.BLACK;

    /**
     * The ambient lighting in the scene. Defaults to no lighting (NONE).
     */
    public AmbientLight ambientLight = AmbientLight.NONE;

    /**
     * The collection of 3D geometries present in the scene. Defaults to an empty collection.
     */
    public Geometries geometries = new Geometries();

    /**
     * List of external light sources in the scene
     */
    public List<LightSource> lights = new java.util.LinkedList<>();


    /**
     * Constructor initializes the scene with a name.
     * Other fields are initialized to their safe default values.
     *
     * @param name the name of the scene
     */
    public Scene(String name) {
        this.name = name;
    }

    // ================= Chaining Setters =================

    /**
     * * Sets the background color of the scene.
     *
     * @param background the desired background color
     * @return this Scene instance (for method chaining)
     */
    public Scene setBackground(Color background) {
        this.background = background;
        return this;
    }

    /**
     * Sets the ambient light of the scene.
     *
     * @param ambientLight the desired ambient light
     * @return this Scene instance (for method chaining)
     */
    public Scene setAmbientLight(AmbientLight ambientLight) {
        this.ambientLight = ambientLight;
        return this;
    }

    /**
     * Sets the geometries in the scene.
     *
     * @param geometries the collection of geometries
     * @return this Scene instance (for method chaining)
     */
    public Scene setGeometries(Geometries geometries) {
        this.geometries = geometries;
        return this;
    }
}