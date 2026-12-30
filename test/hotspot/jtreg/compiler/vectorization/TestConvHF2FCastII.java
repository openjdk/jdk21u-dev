/*
 * Copyright Amazon.com Inc. or its affiliates. All Rights Reserved.
 * DO NOT ALTER OR REMOVE COPYRIGHT NOTICES OR THIS FILE HEADER.
 *
 * This code is free software; you can redistribute it and/or modify it
 * under the terms of the GNU General Public License version 2 only, as
 * published by the Free Software Foundation.
 *
 * This code is distributed in the hope that it will be useful, but WITHOUT
 * ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or
 * FITNESS FOR A PARTICULAR PURPOSE.  See the GNU General Public License
 * version 2 for more details (a copy is included in the LICENSE file that
 * accompanied this code).
 *
 * You should have received a copy of the GNU General Public License version
 * 2 along with this work; if not, write to the Free Software Foundation,
 * Inc., 51 Franklin St, Fifth Floor, Boston, MA 02110-1301 USA.
 *
 * Please contact Oracle, 500 Oracle Parkway, Redwood Shores, CA 94065 USA
 * or visit www.oracle.com if you need additional information or have any
 * questions.
 */

/*
 * @test
 * @bug 8399584
 * @summary Test C2 compilation of Float.float16ToFloat with input from CastII
 * @requires vm.compiler2.enabled
 * @library /test/lib
 * @run main/othervm -Xbatch -XX:-TieredCompilation ${test.main.class}
 */

package compiler.vectorization;

import java.util.Random;
import jdk.test.lib.Asserts;

public class TestConvHF2FCastII {
    private static void convert(short[] src, float[] dst) {
        for (int i = 0; i < 2; i++) {
            dst[i] = Float.float16ToFloat(src[i]);
        }
    }

    public static void main(String[] args) {
        Random random = new Random(0);
        for (int i = 0; i < 20_000; i++) {
            short[] src = new short[2 + random.nextInt(30)];
            for (int j = 0; j < src.length; j++) {
                src[j] = (short) random.nextInt();
            }
            float[] dst = new float[2];
            convert(src, dst);

            for (int j = 0; j < 2; j++) {
                float expected = Float.float16ToFloat(src[j]);
                if (expected != dst[j] && !(Float.isNaN(expected) && Float.isNaN(dst[j]))) {
                    throw new AssertionError("lane " + j + " expected: " + expected + " got: " + dst[j]);
                }
            }
        }
    }
}
