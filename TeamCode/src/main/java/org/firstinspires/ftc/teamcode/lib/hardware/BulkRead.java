package org.firstinspires.ftc.teamcode.lib.hardware;

import com.qualcomm.hardware.lynx.LynxModule;
import com.qualcomm.robotcore.hardware.HardwareMap;

import java.util.List;

/**
 * Puts every hub in MANUAL bulk caching, so all encoder, velocity and digital reads on a hub come
 * from one bulk read until {@link #clearCache()} is called. I2C devices are not part of a bulk read.
 */
public class BulkRead {
    private final List<LynxModule> hubs;

    public BulkRead(HardwareMap hardwareMap) {
        this(hardwareMap.getAll(LynxModule.class));
    }

    public BulkRead(List<LynxModule> hubs) {
        this.hubs = hubs;
        for (LynxModule hub : hubs) {
            hub.setBulkCachingMode(LynxModule.BulkCachingMode.MANUAL);
        }
    }

    /**
     * This OpMode's hubs. The SDK makes new hub objects only when it rebuilds the hardware, as on
     * Restart Robot, so {@code Handoff} uses them to tell whether the hubs were reset.
     */
    public List<LynxModule> hubs() {
        return hubs;
    }

    /** Call once per loop, before anything reads. Until then every read returns last loop's values. */
    public void clearCache() {
        for (LynxModule hub : hubs) {
            hub.clearBulkCache();
        }
    }
}
