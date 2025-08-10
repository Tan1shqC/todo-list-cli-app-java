package com.example.todo;


public class DynamicByteBuffer {
    byte[] buff;
    int pos;
    int capacity;
    int limit;

    private DynamicByteBuffer(int capacity) {
        if(capacity <= 0) {
            throw new IllegalArgumentException("Recieved DynamicByteBuffer capacity less than or equal to zero");
        }

        this.buff = new byte[capacity];
        this.pos = 0;
        this.capacity = capacity;
        this.limit = capacity;
    }

    public void reallocate(int newSize) {
        byte[] replacement = new byte[(newSize)];

        System.arraycopy(buff, 0, replacement, 0, pos);
        buff = replacement;
        capacity = newSize;
        limit = capacity;

        Debug.printf(DebugLevel.LEVEL3, "pos = %d, capacity = %d\n", pos, capacity);
    }

    public void reallocateBuffer() {
        reallocate(2 * capacity);
    }

    public void reallocateBuffer(int extraBytesRequired) {
        if(extraBytesRequired <= 0) {
            throw new IllegalArgumentException("Call to reallocate with extraBytesRequired = 0");
        }

        int newSize = 0;
        int required = extraBytesRequired + pos;
        if(required < (2 * capacity)) { 
            newSize = 2 * capacity;
        }
        else {
            newSize = (2 * required);
        }

        reallocate(newSize);
    }

    public static DynamicByteBuffer allocate() {
        return new DynamicByteBuffer(1024);
    }

    public static DynamicByteBuffer allocate(int capacity) {
        return new DynamicByteBuffer(capacity);
    }

    public void putInt(int val) {
        if(pos + 3 > capacity - 1) {
            reallocateBuffer();
        }

        buff[pos] = (byte) (val >> 24);
        buff[pos + 1] = (byte) (val >> 16);
        buff[pos + 2] = (byte) (val >> 8);
        buff[pos + 3] = (byte) (val);

        Debug.printf(DebugLevel.LEVEL3, "val = %08x\n", val);
        Debug.printf(DebugLevel.LEVEL3, "bytes written = %02x%02x%02x%02x\n", buff[pos], buff[pos + 1], buff[pos + 2], buff[pos + 3]);

        pos += 4;
    }

    public void putShort(short val) {
        if(pos + 1 > capacity - 1) {
            reallocateBuffer();
        }

        buff[pos] = (byte) (val >> 8);
        buff[pos + 1] = (byte) (val);

        Debug.printf(DebugLevel.LEVEL3, "val = %04x\n", val);
        Debug.printf(DebugLevel.LEVEL3, "bytes written = %02x%02x\n", buff[pos], buff[pos + 1]);

        pos += 2;
    }

    public void put(byte[] arr) {
        Debug.printf(DebugLevel.LEVEL3, "pos = %d, arr.length = %d, capacity = %d\n", pos, arr.length, capacity);
        if(pos + arr.length - 1 > capacity - 1) {
            reallocateBuffer(arr.length);
        }

        System.arraycopy(arr, 0, buff, pos, arr.length);
        pos += arr.length;
    }

    public void flip() {
        this.limit = this.pos;
        this.pos = 0;
    }

    public void compact() {
        byte[] replacement = new byte[(pos)];
        System.arraycopy(buff, 0, replacement, 0, pos);
        buff = replacement;
        capacity = replacement.length;
    }

    public int getInt() throws IndexOutOfBoundsException {
        if(pos + 3 > limit - 1) {
            throw new IndexOutOfBoundsException();
        }

        int ret = (((buff[pos] & 0xff) << 24) | ((buff[pos + 1] & 0xff) << 16) | ((buff[pos + 2] & 0xff) << 8) | (buff[pos + 3] & 0xff));
        pos += 4;
        return ret;
    }

    public short getShort() {
        if(pos + 1 > limit - 1) {
            throw new IndexOutOfBoundsException();
        }

        short ret = (short) (((buff[pos] & 0xff) << 8) | (buff[pos + 1] & 0xff));
        pos += 2;
        return ret;
    }

    public boolean getBoolean() {
        short tmp = getShort();

        if(tmp == 1) {
            return true;
        }
        else {
            return false;
        }
    }

    public String getString(int length) {
        if(pos + (2 * length) - 1 > limit - 1) {
            throw new IndexOutOfBoundsException();
        }

        StringBuffer sb = new StringBuffer();
        for(int i = 0; i < length; ++i) {
            sb.append((char) (((buff[pos] & 0xff) << 8) | ((buff[pos + 1]) & 0xff)));
            pos += 2;
        }

        return sb.toString();
    }

    public byte[] array() {
        return buff;
    }
}