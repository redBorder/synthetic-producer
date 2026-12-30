package net.redborder.utils.types;

import junit.framework.TestCase;
import net.redborder.utils.types.impl.IntegerType;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.HashMap;
import java.util.Map;

@RunWith(MockitoJUnitRunner.class)
public class IntegerTypeTest extends TestCase {
    @Test
    public void get() {
        Integer MAX = 67;
        Integer MIN = 0;

        Map<String, Object> opts = new HashMap<>();
        opts.put("max", MAX);
        opts.put("min", MIN);

        IntegerType type = new IntegerType(opts);
        for (int i = 0; i < 999; i++) {
            Integer result = (Integer) type.get();
            if (result > MAX || result < MIN) {
                fail("Integer range violated");
            }
        }
    }

    @Test
    public void rangeBeyondInt() {
        Map<String, Object> opts = new HashMap<>();
        opts.put("min", 1000000000);
        opts.put("max", 4000000000L);
        IntegerType type = new IntegerType(opts);
        for (int i = 0; i < 999; i++) {
            long result = ((Number) type.get()).longValue();
            if (result > 4000000000L || result < 1000000000L) {
                fail("Integer range violated: " + result);
            }
        }
    }
}
