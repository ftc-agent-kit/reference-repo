package org.firstinspires.ftc.teamcode.pedro;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class ConstantsTest {
    @Test
    public void pathsRunAtTheFirstRunSpeedLimit() {
        assertEquals(Constants.FIRST_RUN_PATH_SPEED, (Double) Constants.foresightConfig.maxPathSpeed.get(), 0);
    }
}
