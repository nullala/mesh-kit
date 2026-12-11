# mesh kit

lets you put your own blender models into the game from a runelite plugin.

runelite has no way to create a model from scratch, so this takes a 1 triangle model from the cache, merges a bunch of copies of it and overwrites the vertices/faces/colors with yours.

## what works

- loading .obj + .mtl (triangulate on export!!)
- material colors
- transparency
- moving parts of the model every frame (each blender object = a group)
- changing a material's color at runtime
- front only or double sided faces

no textures. max is around 6000 faces per model, double sided counts twice.

## usage

there's no maven package or anything, just copy `src/main/java/com/meshkit` into your plugin and fix the package name.

parse on startup (not on the client thread):

```java
Mesh mesh = ObjParser.parse(objText, mtlText, 128f); // 128 = 1 tile
```

then on the client thread. create returns null if the cache isn't loaded yet, just try again next frame

```java
MeshModel meshModel = MeshModel.create(client, mesh, PoseLimits.getPoseLimitsAroundMesh(mesh, 0), FaceSides.FRONT);
SceneObject sceneObject = new SceneObject(client, meshModel.getModel());
```

every frame in BeforeRender:

```java
sceneObject.moveTo(player.getLocalLocation(), player.getWorldView().getPlane(), player.getCurrentOrientation());
sceneObject.show();
```

call `sceneObject.registerAgain()` when the gamestate goes to LOGGED_IN, otherwise the model is gone after a scene load. `sceneObject.hide()` on shutdown.

### moving stuff

```java
for (int vertex : mesh.getGroup("Zoinks")) {
    Vector3 rest = mesh.getVertices().get(vertex);
    meshModel.setVertex(vertex, rest.getX(), rest.getY() + lift, rest.getZ());
}
```

"Zoinks" is the object name in blender.

the 2nd arg of getPoseLimitsAroundMesh is how far vertices are allowed to move. if you go past it the model flickers and the gpu plugin throws an assertion error, so set it big enough.

### colors

```java
meshModel.setColorOfFacesWithTag("Turd", 0xFF2A1C);
```

tag = material name.

## example

there's an example plugin in `src/test/java/com/meshkit/example`, run it with `./gradlew run`


<img width="388" height="329" alt="image" src="https://github.com/user-attachments/assets/54009abb-a263-4275-bc64-4ec7cf9519a6" />

this me with suzanne, what think?
