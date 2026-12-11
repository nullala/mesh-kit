package com.meshkit.example;

import com.meshkit.FaceSides;
import com.meshkit.Mesh;
import com.meshkit.MeshModel;
import com.meshkit.ObjParser;
import com.meshkit.PoseLimits;
import com.meshkit.SceneObject;
import com.meshkit.Vector3;
import javax.inject.Inject;

import lombok.extern.slf4j.Slf4j;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.Player;
import net.runelite.api.coords.LocalPoint;
import net.runelite.api.events.BeforeRender;
import net.runelite.api.events.GameStateChanged;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

@Slf4j
@PluginDescriptor(
	name = "Mesh Kit Example",
	description = "mesh kit example",
	tags = {"mesh"}
)
public class MeshExamplePlugin extends Plugin
{
	@Inject
	private Client client;

	@Inject
	private ClientThread clientThread;

	private Mesh mesh;

	private MeshModel meshModel;
	private SceneObject sceneObject;

	private boolean failed = false;
	private boolean wasOddSecond = false;

	@Subscribe
	public void onGameStateChanged(GameStateChanged event) {
		if (event.getGameState() == GameState.LOGGED_IN && sceneObject != null) {
			sceneObject.registerAgain();
		}
	}

	@Subscribe
	public void onBeforeRender(BeforeRender event) {
		if (failed) {
			return;
		}

		Player player = client.getLocalPlayer();
		if (player == null) {
			return;
		}

		if (sceneObject == null) {
			try {
				meshModel = MeshModel.create(client, mesh, PoseLimits.getPoseLimitsAroundMesh(mesh, 500), FaceSides.FRONT_AND_BACK);
			} catch (IllegalStateException e) {
				log.warn("failed to create model", e);
				failed = true;
				return;
			}

			if (meshModel == null) {
				return;
			}

			sceneObject = new SceneObject(client, meshModel.getModel());
		}

		sceneObject.moveTo(player.getLocalLocation(), player.getWorldView().getPlane(), player.getCurrentOrientation());
		sceneObject.raise(150);
		sceneObject.show();

		float lift = (float) Math.sin(client.getGameCycle() / 25.0) * 500;
		for (int vertex : mesh.getGroup("Cube")) {
			Vector3 atRest = mesh.getVertices().get(vertex);
			meshModel.setVertex(vertex, atRest.getX(), atRest.getY() + lift, atRest.getZ());
		}

		boolean isOddSecond = client.getGameCycle() / 50 % 2 == 1;
		if (isOddSecond != wasOddSecond) {
			wasOddSecond = isOddSecond;
			meshModel.setColorOfFacesWithTag("Material", isOddSecond ? 0xFF0000 : 0x00FF00);
		}
	}

	private static String readResource(String name) throws IOException {
		try (InputStream is = MeshExamplePlugin.class.getResourceAsStream(name)) {
			if (is == null) {
				throw new FileNotFoundException(name + " not found");
			}
			return new String(is.readAllBytes(), StandardCharsets.UTF_8);
		}
	}

	@Override
	protected void startUp() throws IOException
	{
		failed = false;
		mesh = ObjParser.parse(readResource("box.obj"), readResource("box.mtl"), 128f);
		log.info("mesh kit example started");
	}

	@Override
	protected void shutDown()
	{
		clientThread.invoke(() -> {
			if (sceneObject != null) {
				sceneObject.hide();
				sceneObject = null;
				meshModel = null;
			}
		});
	}
}
