package com.example.todo;


public class DynamicByteBufferTest {
    private static int total = 0;
    private static int passed = 0;
    public static void main(String[] args) {
        run("testAllocate", DynamicByteBufferTest::testAllocate);
        run("testPutInt", DynamicByteBufferTest::testPutInt);
        run("testPutShort", DynamicByteBufferTest::testPutShort);
        run("testPut", DynamicByteBufferTest::testPut);
        run("testReallocate", DynamicByteBufferTest::testReallocate);

        Debug.printf(DebugLevel.LEVEL1, "\n" + passed + " / " + total + " tests passed.\n");
    }

    private static void run(String name, Runnable test) {
        total++;
        try {
            Debug.printf(DebugLevel.LEVEL1, "Testing " + name + "...\n");
            test.run();
            Debug.printf(DebugLevel.LEVEL1, "✅ " + name + "\n");
            passed++;
        } catch (AssertionError e) {
            Debug.printf(DebugLevel.LEVEL1, "❌ " + name + ": " + e.getMessage() + "\n");
        } catch (Exception e) {
            Debug.printf(DebugLevel.LEVEL1, "❌ " + name + ": threw exception " + e + "\n");
        }
        System.err.printf("\n");
    }


    public static void testAllocate() {
        try {
            DynamicByteBuffer.allocate(-5);
            throw new AssertionError("Expected IllegalArgumentException in call to allocate()");
        }
        catch(IllegalArgumentException e) {
            // expected
        }
    }

    public static void testPutInt() {
        DynamicByteBuffer dbb = DynamicByteBuffer.allocate();
        dbb.putInt(0x8100001a);
    }

    public static void testPutShort() {
        DynamicByteBuffer dbb = DynamicByteBuffer.allocate();
        dbb.putShort((short) 0xff10);
    }
    
    public static void testPut() {
        DynamicByteBuffer dbb = DynamicByteBuffer.allocate();
        byte[] arr = new byte[2049];
        dbb.put(arr);
    }
    
    public static void testReallocate() {
        DynamicByteBuffer dbb = DynamicByteBuffer.allocate();
        byte[] testArr1 = new byte[1024];
        dbb.put(testArr1);
        dbb.putInt(0x80000001);
    }
}
