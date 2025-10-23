/*
 * 涅槃科技 and 风横
 * https://npyyds.top/
 * https://gitee.com/newNP/
 * https://github.com/NirvanaTec/
 * 最终解释权归涅槃科技所有，涅槃科技版权所有。
 */
package loader;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.security.ProtectionDomain;
import java.util.Set;

public class Loader extends Thread {

    private static String account = "";
    public static int port;
    private static PrintWriter writer;
    private static boolean isLog;

    static {
        File file = new File("C:\\FaithX\\Debug.log");
        if (file.exists()) {
            try {
                writer = new PrintWriter(file);
            } catch (IOException e) {
                Loader.println(e);
            }
            isLog = true;
            writer.println("Starting!");
            writer.flush();
        }
    }

    private final byte[][] classes;

    public Loader(final byte[][] classes) {
        this.classes = classes;
    }

    @SafeVarargs
    public static <T> void println(T... values) {
        if (!isLog) {
            return;
        }
        for (T value : values) {
            if (value == null) {
                continue;
            }
            try {
                System.out.print(value);
                writer.print(value);
            } catch (Exception ignored) {
            }
        }
        try {
            System.out.println();
            writer.println();
            writer.flush();
        } catch (Exception ignored) {
        }
    }

    public static int a(final byte[][] array, String account) {
        try {
            Loader.account = account;
            Loader loader = new Loader(array);
            loader.start();
            loader.join();
            for (int i = 0; i < 2048 && port == 0; i++) {
                Thread.sleep(100);
            }
            return port;
        } catch (Exception e) {
            Loader.println(e);
        }
        return -1;
    }

    public static byte[][] a(final int n) {
        return new byte[n][];
    }

    @Override
    public void run() {
        try {
            // println("----Nirvana AND Space---");
            String className = this.getClass().getName() + "Injection";

            ClassLoader contextClassLoader = null;
            Set<Thread> threadAllKey = Thread.getAllStackTraces().keySet();
            for (final Thread thread : threadAllKey) {
                ClassLoader threadLoader = thread.getContextClassLoader();
                if (threadLoader == null) {
                    continue;
                }
                String name = threadLoader.getClass().getName();
                if (name.contains("LaunchClassLoader") || name.contains("RelaunchClassLoader")) {
                    contextClassLoader = threadLoader;
                    println("1A" + name);
                }
                // println("1B" + name);
            }

            if (contextClassLoader == null) {
                // println("2AContextClassLoader");
                return;
            }

            // println("Unsafe");
            Class<?> unsafeClass = Class.forName("sun.misc.Unsafe");
            Field field = unsafeClass.getDeclaredField("theUnsafe");
            field.setAccessible(true);
            this.setContextClassLoader(contextClassLoader);
            Method defineClass = ClassLoader.class.getDeclaredMethod("defineClass", String.class, byte[].class, Integer.TYPE, Integer.TYPE, ProtectionDomain.class);
            defineClass.setAccessible(true);

            Class<?> endpoint = null;

            // println("Load" + this.classes.length + "....");
            for (final byte[] array : this.classes) {
                if (array == null) {
                    // println("3ANull");
                    continue;
                }
                // println("DefineClass");
                Class<?> clazz = (Class<?>) defineClass.invoke(contextClassLoader, null, array, 0, array.length, contextClassLoader.getClass().getProtectionDomain());
                String name = clazz.getName();
                // println("4A" + name);
                if (name.contains(className)) {
                    // println("Loading....");
                    endpoint = clazz;
                }
            }

            if (endpoint == null) {
                // println("5ANull");
                return;
            }

            // println("Invoke");
            // println(endpoint.getName());

            // Load
            // Method method = endpoint.getDeclaredMethod("Load");
            for (Method method : endpoint.getDeclaredMethods()) {
                // println(method.getName());
                if (!Modifier.isPublic(method.getModifiers())) {
                    continue;
                }
                if (!Modifier.isStatic(method.getModifiers())) {
                    continue;
                }
                if (method.getReturnType() != void.class) {
                    continue;
                }
                // println("Invoke");
                method.invoke(null, account);
                break;
            }

            // println("----Nirvana AND Space---");

        } catch (Exception e) {
            Loader.println(e);
        }

    }
}