package net.redborder.utils.types.impl;

import net.redborder.utils.types.Type;

import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

public class IntegerType implements Type {
    private final long max, min;
    private final Boolean negative;

    // min and max can be beyond the range of an int (src_asnum of rb_event.yml goes to 4000000000)
    public IntegerType(Map<String, Object> params) {
        Number maxParam = (Number) params.get("max");
        Number minParam = (Number) params.get("min");
        this.negative = (Boolean) params.get("negative");
        this.max = maxParam == null ? Integer.MAX_VALUE : maxParam.longValue() + 1;
        this.min = minParam == null ? 0 : minParam.longValue();
    }

    @Override
    public Object get() {
        long value = max != min ? ThreadLocalRandom.current().nextLong(min, max) : max;
        if (negative != null && negative) value = -value;
        // An Integer when it fits, as before (the JSON is the same either way)
        return value >= Integer.MIN_VALUE && value <= Integer.MAX_VALUE ? (Object) (int) value : (Object) value;
    }
}
