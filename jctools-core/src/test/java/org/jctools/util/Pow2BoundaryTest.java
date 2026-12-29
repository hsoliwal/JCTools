/*
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.jctools.util;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Pow2BoundaryTest
{
    @Test
    public void zeroIsNotPositivePowerOfTwo()
    {
        assertFalse(Pow2.isPowerOfTwo(0));
    }

    @Test
    public void signBitIsNotPositivePowerOfTwo()
    {
        assertFalse(Pow2.isPowerOfTwo(Integer.MIN_VALUE));
    }

    @Test(expected = IllegalArgumentException.class)
    public void zeroAlignmentIsRejected()
    {
        Pow2.align(137, 0);
    }

    @Test(expected = IllegalArgumentException.class)
    public void signBitAlignmentIsRejected()
    {
        Pow2.align(137, Integer.MIN_VALUE);
    }

    @Test
    public void positivePowerOfTwoAndNeighbours()
    {
        for (int shift = 0; shift <= 30; shift++)
        {
            int value = 1 << shift;
            assertTrue(Pow2.isPowerOfTwo(value));
            if (shift > 1)
            {
                assertFalse(Pow2.isPowerOfTwo(value - 1));
                assertFalse(Pow2.isPowerOfTwo(value + 1));
            }
        }
        assertFalse(Pow2.isPowerOfTwo(-1));
        assertFalse(Pow2.isPowerOfTwo(Integer.MAX_VALUE));
    }

    @Test
    public void positiveAlignmentMatchesIndependentArithmetic()
    {
        long[] values = {-1073741825L, -17, -1, 0, 1, 2, 127, 137,
                1073741823L, 1073741824L, 1073741825L};
        for (int shift = 0; shift <= 30; shift++)
        {
            int alignment = 1 << shift;
            for (long value : values)
            {
                long rem = Math.floorMod(value, (long) alignment);
                long expected = rem == 0 ? value : value + alignment - rem;
                assertEquals(expected, Pow2.align(value, alignment));
            }
        }
    }

    @Test(expected = IllegalArgumentException.class)
    public void nonPowerOfTwoAlignmentStillRejected()
    {
        Pow2.align(137, 3);
    }

    @Test(expected = ArithmeticException.class)
    public void unrepresentableAlignmentIsRejected()
    {
        Pow2.align(Long.MAX_VALUE, 2);
    }

    @Test
    public void maximumRepresentableAlignmentIsPreserved()
    {
        for (int shift = 0; shift <= 30; shift++)
        {
            int alignment = 1 << shift;
            long max = Long.MAX_VALUE - (alignment - 1L);
            assertEquals(max, Pow2.align(max, alignment));
        }
        assertEquals(Long.MIN_VALUE, Pow2.align(Long.MIN_VALUE, 2));
    }
}
