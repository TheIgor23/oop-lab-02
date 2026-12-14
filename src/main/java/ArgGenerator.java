import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Map;
import java.util.Random;

public class ArgGenerator {

    private final Random random = new Random();

    private final Map<Class<?>, Object> DEF_ARGS = Map.of(
            int.class, random.nextInt(),
            long.class, random.nextLong(),
            double.class, random.nextDouble(),
            float.class, random.nextFloat(),
            short.class, (short) random.nextInt(10000),
            byte.class, (byte) random.nextInt(250),
            char.class, ('A' + random.nextInt(26)),
            boolean.class, random.nextBoolean(),
            String.class, "string");

    private Object generateArr(Class<?> type) {
        int ARR_MAX_LEN = 10;
        Object array = Array.newInstance(type.getComponentType(), ARR_MAX_LEN);
        for (int i = 0; i < ARR_MAX_LEN; i++) {
            Object val = DEF_ARGS.get(type.getComponentType());
            Array.set(array, i, val);
        }
        return array;
    }

    public Object[] getArgs(Class<?>[] types) throws ReflectiveOperationException {

        Object[] values = new Object[types.length];
        for (int i = 0; i < types.length; i++) {
            values[i] = generate(types[i]);
        }
        return values;
    }

    private Object createObject(Class<?> type) throws ReflectiveOperationException  {
        Constructor<?>[] constructors = type.getDeclaredConstructors();
        Arrays.sort(constructors, Comparator.comparingInt(Constructor::getParameterCount));

        for (Constructor<?> constructor : constructors) {
            if (!constructor.trySetAccessible()) {
                continue;
            }
            Object[] values = new Object[constructor.getParameterCount()];
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            for (int i = 0; i < parameterTypes.length; i++) {
                values[i] = generate(parameterTypes[i]);
            }
            try {
                return constructor.newInstance(values);
            } catch (InvocationTargetException _) {}
        }
        return null;
    }

    private Object generate(Class<?> type) throws ReflectiveOperationException {
        if (type.isArray()) {
            return generateArr(type);
        }
        Object def_arg = DEF_ARGS.get(type);
        if (def_arg != null) {
            return def_arg;
        }
        return createObject(type);
    }

}
