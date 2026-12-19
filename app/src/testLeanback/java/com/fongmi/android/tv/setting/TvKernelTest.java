package com.fongmi.android.tv.setting;

import org.junit.Test;

import static org.junit.Assert.*;

public class TvKernelTest {
    @Test
    public void staleKernelCannotReturnThroughDialogOrFallback() {
        assertArrayEquals(new int[]{0, 1, 2}, PlayerSetting.KERNEL_ORDER);
        assertArrayEquals(new String[]{"EXO", "IJK", "System"},
                PlayerSetting.orderKernels(new String[]{"EXO", "IJK", "System", "MPV"}));
        assertFalse(PlayerSetting.isPlayerAvailable(3));
        assertEquals(PlayerSetting.EXO, PlayerSetting.sanitizePlayer(3));
        assertEquals(PlayerSetting.EXO, PlayerSetting.nextPlayer(PlayerSetting.SYSTEM));

        boolean[] tried = new boolean[PlayerSetting.kernelIndexSize()];
        for (int kernel : PlayerSetting.KERNEL_ORDER) {
            assertEquals(kernel, PlayerSetting.firstUntriedPlayer(tried));
            tried[kernel] = true;
        }
        assertEquals(PlayerSetting.NONE, PlayerSetting.firstUntriedPlayer(tried));
    }
}
