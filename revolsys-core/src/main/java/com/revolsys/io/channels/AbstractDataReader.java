package com.revolsys.io.channels;

import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

import com.revolsys.exception.Exceptions;
import com.revolsys.io.DelegatingInputStream;
import com.revolsys.io.EndOfFileException;

public abstract class AbstractDataReader extends InputStream implements DataReader {

  public static final int DEFAULT_BUFFER_SIZE = 8192;

  protected ByteBuffer buffer;

  protected ByteBuffer inBuffer;

  protected final int inSize;

  private long readPosition = 0;

  private final boolean seekable;

  private final byte[] tempBytes = new byte[8];

  private boolean closed;

  protected ByteBuffer tempBuffer = ByteBuffer.wrap(this.tempBytes);

  private byte[] unreadBytes;

  private ByteBuffer unreadBuffer;

  private InputStream wrapStream;

  private int lastLimit = 0;

  public AbstractDataReader() {
    this(null, false);
  }

  public AbstractDataReader(final ByteBuffer buffer, final boolean seekable) {
    if (buffer == null) {
      this.inBuffer = ByteBuffer.allocate(DEFAULT_BUFFER_SIZE);
    } else {
      this.inBuffer = buffer;
      this.inBuffer.clear();
    }
    this.inBuffer.flip();
    this.inSize = this.inBuffer.capacity();
    this.buffer = this.inBuffer;
    this.tempBuffer.order(this.inBuffer.order());
    this.seekable = seekable;
  }

  public AbstractDataReader(final int bufferSize) {
    this(ByteBuffer.allocate(bufferSize), false);
  }

  protected void afterSeek() {
    clearUnreadBuffer();
    this.buffer.clear();
    this.buffer.flip();
  }

  @Override
  public InputStream asInputStream() {
    return this;
  }

  private ByteBuffer clearUnreadBuffer() {
    if (this.buffer == this.unreadBuffer) {
      if (this.unreadBuffer != null) {
        this.unreadBuffer.position(this.unreadBuffer.capacity());
      }
      this.buffer = this.inBuffer;
    }
    return this.buffer;
  }

  @Override
  public void close() {
    this.closed = true;
    this.buffer = null;
    this.unreadBuffer = null;
    this.inBuffer = null;
    this.tempBuffer = null;
  }

  private ByteBuffer ensureBytes(final int count) {
    final int remaining = this.buffer.remaining();
    if (remaining == 0) {
      ensureRemaining();
      return this.buffer;
    } else if (remaining < count) {
      this.tempBuffer.clear();
      this.tempBuffer.limit(count);
      this.tempBuffer.put(this.buffer);
      ensureRemaining();
      this.tempBuffer.put(this.buffer);
      return this.tempBuffer;
    } else {
      return this.buffer;
    }
  }

  private ByteBuffer ensureBytes(final int count) {
    final int remaining = this.buffer.remaining();
    if (remaining == 0) {
      ensureRemaining();
      return this.buffer;
    } else if (remaining < count) {
      this.tempBuffer.clear();
      this.tempBuffer.limit(count);
      this.tempBuffer.put(this.buffer);
      ensureRemaining();
      this.tempBuffer.put(this.buffer);
      return this.tempBuffer;
    } else {
      return this.buffer;
    }
  }

  // todo see if this loops
  private int ensureRemaining() {
    ByteBuffer buffer = this.buffer;
    int remaining = buffer.remaining();
    if (remaining == 0) {
      if (buffer == this.unreadBuffer) {
        buffer = clearUnreadBuffer();
        buffer = this.buffer;
        remaining = buffer.remaining();
        if (remaining > 0) {
          return remaining;
        }
      }
      try {
        if (buffer.limit() != 0) {
          this.lastLimit = buffer.limit();
        }
        buffer.clear();
        while (remaining == 0) {
          final int readCount = readInternal(buffer);
          buffer.flip();
          if (readCount == -1) {
            return -1;
          } else if (readCount == 0) {
            buffer.clear();
          } else {
            this.readPosition += readCount;
            remaining = buffer.remaining();
          }
        }
      } catch (final IOException e) {
        throw Exceptions.toRuntimeException(e);
      }
    }
    return remaining;
  }

  @Override
  public int getAvailable() {
    return this.buffer.remaining();
  }

  @Override
  public byte getByte() {
    if (this.buffer.remaining() == 0) {
      if (ensureRemaining() == -1) {
        throw new EndOfFileException();
      }
    }
    return this.buffer.get();
  }

  @Override
  public ByteOrder getByteOrder() {
    return this.buffer.order();
  }

  @Override
  public int getBytes(final byte[] bytes, final int offset, final int byteCount) {
    int remaining = this.buffer.remaining();
    if (remaining == 0) {
      remaining = ensureRemaining();
      if (remaining == -1) {
        return -1;
      }
    }
    if (remaining < byteCount) {
      int readOffset = remaining;
      this.buffer.get(bytes, offset, readOffset);
      do {
        int bytesToRead = byteCount - readOffset;
        final int limit = this.buffer.limit();
        if (bytesToRead > limit) {
          bytesToRead = limit;
        }
        remaining = ensureRemaining();
        if (remaining == -1) {
          if (readOffset == 0) {
            return -1;
          } else {
            return readOffset;
          }
        }
        if (bytesToRead > remaining) {
          bytesToRead = remaining;
        }
        this.buffer.get(bytes, offset + readOffset, bytesToRead);
        readOffset += bytesToRead;
      } while (readOffset < byteCount);
    } else {
      this.buffer.get(bytes);
    }
    return byteCount;
  }

  @Override
  public byte[] getBytes(final int byteCount) {
    final byte[] bytes = new byte[byteCount];
    getBytes(bytes);
    return bytes;
  }

  @Override
  public byte[] getBytes(final long offset, final int byteCount) {
    throw new IllegalArgumentException("getBytes at offset Not supported");
  }

  @Override
  public double getDouble() {
    return ensureBytes(8).getDouble();
  }

  @Override
  public float getFloat() {
    return ensureBytes(4).getFloat();
  }

  @Override
  public InputStream getInputStream(final long offset, final int size) {
    throw new IllegalArgumentException("Channel not seekable");
  }

  @Override
  public int getInt() {
    return ensureBytes(4).getInt();
  }

  @Override
  public long getLong() {
    return ensureBytes(8).getLong();
  }

  @Override
  public short getShort() {
    return ensureBytes(2).getShort();
  }

  @Override
  public String getString(final int byteCount, final Charset charset) {
    final byte[] bytes = getBytes(byteCount);
    int i = 0;
    for (; i < bytes.length; i++) {
      final byte character = bytes[i];
      if (character == 0) {
        return new String(bytes, 0, i, charset);
      }
    }
    return new String(bytes, 0, i, charset);
  }

  @Override
  public String getStringUtf8ByteCount() {
    final int byteCount = getInt();
    if (byteCount < 0) {
      return null;
    } else if (byteCount == 0) {
      return "";
    } else {
      return getString(byteCount, StandardCharsets.UTF_8);
    }
  }

  @Override
  public InputStream getWrapStream() {
    if (this.wrapStream == null) {
      this.wrapStream = new DelegatingInputStream(this) {
        @Override
        public void close() throws IOException {
        }
      };
    }
    return this.wrapStream;
  }

  @Override
  public boolean isByte(final byte expected) {
    if (this.buffer.remaining() == 0) {
      if (ensureRemaining() == -1) {
        return false;
      }
    }
    final byte b = this.buffer.get();
    unreadByte(b);
    return expected == b;
  }

  @Override
  public boolean isByte(final char expected) {
    if (this.buffer.remaining() == 0) {
      if (ensureRemaining() == -1) {
        return false;
      }
    }
    final byte b = this.buffer.get();
    unreadByte(b);
    return expected == ((char)b & 0xFF);
  }

  @Override
  public boolean isClosed() {
    return this.closed;
  }

  @Override
  public boolean isSeekable() {
    return this.seekable;
  }

  @Override
  public long position() {
    long position = this.readPosition - this.buffer.remaining();
    if (this.buffer != this.inBuffer) {
      position -= this.inBuffer.remaining();
    }
    return position;
  }

  @Override
  public int read() {
    if (this.buffer.remaining() == 0) {
      if (ensureRemaining() == -1) {
        return -1;
      }
    }
    final byte b = this.buffer.get();
    return b & 0xff;
  }

  @Override
  public int read(final byte[] bytes, final int offset, int length) throws IOException {
    int remaining = this.buffer.remaining();
    if (remaining == 0) {
      remaining = ensureRemaining();
      if (remaining == -1) {
        return -1;
      }
    }
    if (length > remaining) {
      length = remaining;
    }
    this.buffer.get(bytes, offset, length);
    return length;
  }

  @Override
  public int read(final ByteBuffer buffer) {
    int readRemaining = this.buffer.remaining();
    if (readRemaining == 0) {
      readRemaining = ensureRemaining();
      if (readRemaining == -1) {
        return -1;
      }
    }
    final ByteBuffer readBuffer = this.buffer;
    final int writerRemaining = buffer.remaining();
    if (readRemaining <= writerRemaining) {
      buffer.put(readBuffer);
      return readRemaining;
    } else {
      final int readLimit = readBuffer.limit();
      readBuffer.limit(readBuffer.position() + writerRemaining);
      buffer.put(readBuffer);
      readBuffer.limit(readLimit);
      return writerRemaining;
    }
  }

  @Override
  public int readAll(final ByteBuffer buffer) {
    final int size = buffer.remaining();
    try {
      while (buffer.hasRemaining()) {
        final var count = readInternal(buffer);
        if (count < 0) {
          throw new EndOfFileException();
        }
      }
    } catch (final IOException e) {
      throw Exceptions.toRuntimeException(e);
    }
    buffer.flip();
    return size;
  }

  @Override
  public int readAll(final ByteBuffer buffer) {
    final int size = buffer.remaining();
    try {
      while (buffer.hasRemaining()) {
        final var count = readInternal(buffer);
        if (count < 0) {
          throw new EndOfFileException();
        }
      }
    } catch (final IOException e) {
      throw Exceptions.toRuntimeException(e);
    }
    buffer.flip();
    return size;
  }

  protected abstract int readInternal(ByteBuffer buffer) throws IOException;

  @Override
  public void seek(final long position) {
    final long currentPosition = position();
    if (position >= currentPosition) {
      final long offset = position - currentPosition;

      skipBytes((int)offset);
    } else {
      throw new IllegalArgumentException("Seek no supported");
    }
  }

  @Override
  public void seekEnd(final long distance) {
    throw new IllegalArgumentException("Seek not supported");
  }

  @Override
  public AbstractDataReader setByteOrder(final ByteOrder byteOrder) {
    this.buffer.order(byteOrder);
    this.tempBuffer.order(byteOrder);
    return this;
  }

  @Override
  public DataReader setUnreadSize(final int unreadSize) {
    if (this.unreadBuffer == null) {
      this.unreadBytes = new byte[unreadSize];
      this.unreadBuffer = ByteBuffer.wrap(this.unreadBytes)
        .order(this.inBuffer.order())
        .position(unreadSize);
    } else {
      throw new IllegalArgumentException("Cannot change unread size");
    }
    return this;
  }

  @Override
  public void skipBytes(int count) {
    int remaining = this.buffer.remaining();
    if (count < remaining) {
    } else if (isSeekable()) {
      final long newPosition = position() + count;
      seek(newPosition);
      return;
    } else {
      while (count > remaining) {
        count -= remaining;
        this.buffer.position(this.buffer.limit());
        remaining = this.buffer.remaining();
        if (remaining == 0) {
          remaining = ensureRemaining();
          if (remaining == -1) {
            return;
          }
        }
      }
    }
    final int position = this.buffer.position() + count;
    this.buffer.position(position);
  }

  @Override
  public String toFullString() {
    final int originalPosition = this.buffer.position();
    final int originalLimit = this.buffer.limit();
    try {
      this.buffer.position(0);

      final byte[] data = new byte[this.buffer.limit()];
      this.buffer.get(data);
      return new String(data, StandardCharsets.US_ASCII);
    } finally {
      this.buffer.position(originalPosition);
      this.buffer.position(originalLimit);
    }
  }

  @Override
  public String toString() {
    return toString(this.buffer);
  }

  private String toString(final ByteBuffer buffer) {
    final int originalPosition = buffer.position();
    final int originalLimit = buffer.limit();
    try {
      int i = originalPosition;
      final int max = buffer.limit();
      if (buffer.remaining() == 0) {
        if (buffer.limit() == 0) {
          buffer.position(0);
          i = this.lastLimit;
          buffer.limit(i);
        } else {
          buffer.position(0);
        }
      }
      final int min = Math.max(0, i - 500);
      buffer.position(min);
      final byte[] before = new byte[i - min];
      buffer.get(before);
      char c;
      byte[] after;
      try {
        c = (char)buffer.get();
        after = new byte[max - i - 1];
        buffer.get(after);
      } catch (final Exception e) {
        c = ' ';
        after = new byte[0];
      }
      return new String(before, StandardCharsets.US_ASCII) + "█" + ((Character)c).toString()
        .replaceAll("\\r", "\\n") + "█" + new String(after, StandardCharsets.US_ASCII);
    } finally {
      buffer.position(originalPosition);
      buffer.limit(originalLimit);
    }
  }

  @Override
  public void unreadByte(final byte b) {
    ByteBuffer buffer = this.buffer;
    final ByteBuffer unreadBuffer = this.unreadBuffer;
    if (buffer.remaining() == buffer.limit()) {
      if (buffer == unreadBuffer) {
        throw new IllegalArgumentException("Exceeded unread capacity");
      } else {
        buffer = this.buffer = this.unreadBuffer;
      }
    }

    final int newPosition = this.buffer.position() - 1;
    if (buffer == unreadBuffer) {
      this.unreadBytes[newPosition] = b;
      unreadBuffer.position(newPosition);
    } else {
      this.buffer.position(newPosition);
      this.buffer.put(b);
      this.buffer.position(newPosition);
    }
  }
}
