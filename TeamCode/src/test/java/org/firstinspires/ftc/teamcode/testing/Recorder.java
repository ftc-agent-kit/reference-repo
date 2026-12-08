package org.firstinspires.ftc.teamcode.testing;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Builds a stand-in for a hardware interface, such as {@code DcMotorEx} or {@code Servo}, that
 * records every call and answers with zero, false or null. Tests count the calls to check what
 * would have reached the hub.
 */
public final class Recorder {
    private final List<String> calls = new ArrayList<>();
    private final List<Object[]> arguments = new ArrayList<>();
    private final Map<String, Object> answers = new HashMap<>();

    public <T> T fake(Class<T> type) {
        Object proxy = Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[] {type}, (self, method, args) -> {
            switch (method.getName()) {
                case "hashCode": return System.identityHashCode(self);
                case "equals": return self == args[0];
                case "toString": return "fake " + type.getSimpleName();
            }
            calls.add(method.getName());
            arguments.add(args == null ? new Object[0] : args);
            if (answers.containsKey(method.getName())) {
                Object answer = answers.get(method.getName());
                return answer instanceof Supplier ? ((Supplier<?>) answer).get() : answer;
            }
            return zeroOf(method.getReturnType());
        });
        return type.cast(proxy);
    }

    /** From now on, calls to the method return this value. A {@link Supplier} is asked at each call. */
    public void answer(String method, Object value) {
        answers.put(method, value);
    }

    public int count(String method) {
        int n = 0;
        for (String call : calls) if (call.equals(method)) n++;
        return n;
    }

    /** Every call's method name, in the order the calls came. */
    public List<String> calls() {
        return new ArrayList<>(calls);
    }

    /** The first argument of each call to the method, in order. */
    public List<Object> arguments(String method) {
        List<Object> firsts = new ArrayList<>();
        for (int i = 0; i < calls.size(); i++) {
            if (calls.get(i).equals(method)) firsts.add(arguments.get(i)[0]);
        }
        return firsts;
    }

    /** All the arguments of each call to the method, in order. */
    public List<Object[]> argumentLists(String method) {
        List<Object[]> lists = new ArrayList<>();
        for (int i = 0; i < calls.size(); i++) {
            if (calls.get(i).equals(method)) lists.add(arguments.get(i));
        }
        return lists;
    }

    /** The first argument of the last call to the method. */
    public Object lastArgument(String method) {
        for (int i = calls.size() - 1; i >= 0; i--) {
            if (calls.get(i).equals(method)) return arguments.get(i)[0];
        }
        throw new AssertionError(method + " was never called");
    }

    private static Object zeroOf(Class<?> type) {
        if (type == boolean.class) return false;
        if (type == int.class) return 0;
        if (type == long.class) return 0L;
        if (type == double.class) return 0.0;
        if (type == float.class) return 0f;
        if (type == short.class) return (short) 0;
        if (type == byte.class) return (byte) 0;
        if (type == char.class) return (char) 0;
        return null;
    }
}
