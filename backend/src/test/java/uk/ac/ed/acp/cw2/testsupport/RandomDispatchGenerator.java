package uk.ac.ed.acp.cw2.testsupport;

import uk.ac.ed.acp.cw2.dto.DispatchRequirements;
import uk.ac.ed.acp.cw2.dto.MedDispatchRec;
import uk.ac.ed.acp.cw2.model.LngLat;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Fixed-seed generator of 1-5 dispatch batches inside a bounding box around Edinburgh,
 * for R1-S2's 1000-random-request statistical test. Fixed seed so a failing batch can be
 * reproduced exactly.
 */
public final class RandomDispatchGenerator {

    public static final long DEFAULT_SEED = 42L;

    private static final double MIN_LNG = -3.19;
    private static final double MAX_LNG = -3.16;
    private static final double MIN_LAT = 55.94;
    private static final double MAX_LAT = 55.95;

    private final Random random;
    private int nextId = 1;

    public RandomDispatchGenerator() {
        this(DEFAULT_SEED);
    }

    public RandomDispatchGenerator(long seed) {
        this.random = new Random(seed);
    }

    /** One batch of 1 to 5 dispatches, as calcDeliveryPath expects per request. */
    public List<MedDispatchRec> nextBatch() {
        int size = 1 + random.nextInt(5);
        List<MedDispatchRec> batch = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            batch.add(nextDispatch());
        }
        return batch;
    }

    private MedDispatchRec nextDispatch() {
        double lng = MIN_LNG + random.nextDouble() * (MAX_LNG - MIN_LNG);
        double lat = MIN_LAT + random.nextDouble() * (MAX_LAT - MIN_LAT);
        double capacity = 0.5 + random.nextDouble() * 4.5;
        Boolean cooling = random.nextBoolean();
        Boolean heating = random.nextBoolean();
        Double maxCost = random.nextBoolean() ? 50.0 + random.nextDouble() * 500.0 : null;

        return MedDispatchRec.builder()
                .id(nextId++)
                .delivery(new LngLat(lng, lat))
                .requirements(DispatchRequirements.builder()
                        .capacity(capacity)
                        .cooling(cooling)
                        .heating(heating)
                        .maxCost(maxCost)
                        .build())
                .build();
    }
}
