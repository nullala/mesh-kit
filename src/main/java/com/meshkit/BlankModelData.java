package com.meshkit;

import lombok.extern.slf4j.Slf4j;
import net.runelite.api.Client;
import net.runelite.api.ModelData;

import javax.annotation.Nullable;
import java.util.Arrays;

@Slf4j
public class BlankModelData {

    private static final int ONE_TRIANGLE_MODEL = 823;
    private static final int DISTANCE_BETWEEN_COPIES = 4096;

    private BlankModelData() {

    }

    @Nullable
    public static ModelData getModelDataWithEnoughRoom(Client client, int vertexCount, int faceCount, boolean withTransparency) {
        ModelData donor = client.loadModelData(ONE_TRIANGLE_MODEL);
        if (donor == null) {
            return null;
        }

        int copies = Math.max(faceCount, (vertexCount + 2) / 3);
        ModelData[] donors = new ModelData[copies];
        for (int i = 0; i < donors.length; i++) {
            ModelData data = donor.shallowCopy().cloneVertices();
            data.translate(0, -DISTANCE_BETWEEN_COPIES * (i + 1), 0);
            donors[i] = data;
        }

        ModelData merged = client.mergeModels(donors);

        log.debug("one donor: {} vertices {} faces", donor.getVerticesCount(), donor.getFaceCount());
        log.debug("merged: {} vertices {} faces", merged.getVerticesCount(), merged.getFaceCount());

        if (merged.getVerticesCount() < vertexCount || merged.getFaceCount() < faceCount) {
            throw new IllegalStateException("not enough room in merged model");
        }

        wipe(merged, withTransparency);
        return merged;
    }

    private static void wipe(ModelData data, boolean withTransparency) {
        data.cloneTransparencies(withTransparency);
        if (data.getFaceTransparencies() != null) {
            Arrays.fill(data.getFaceTransparencies(), (byte)0);
        }
        Arrays.fill(data.getVerticesX(), 0);
        Arrays.fill(data.getVerticesY(), 0);
        Arrays.fill(data.getVerticesZ(), 0);

        Arrays.fill(data.getFaceIndices1(), 0);
        Arrays.fill(data.getFaceIndices2(), 0);
        Arrays.fill(data.getFaceIndices3(), 0);
    }

}
