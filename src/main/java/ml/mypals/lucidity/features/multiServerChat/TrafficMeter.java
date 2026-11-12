package ml.mypals.lucidity.features.multiServerChat;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelDuplexHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelPromise;

import java.util.concurrent.atomic.LongAdder;

final class TrafficMeter extends ChannelDuplexHandler {
    final LongAdder bytesIn = new LongAdder();
    final LongAdder bytesOut = new LongAdder();
    final LongAdder networkNanos = new LongAdder();
    final LongAdder mainThreadNanos = new LongAdder();
    final LongAdder handledPackets = new LongAdder();

    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) {
        if (msg instanceof ByteBuf buf) {
            this.bytesIn.add(buf.readableBytes());
        }
        long start = System.nanoTime();
        try {
            ctx.fireChannelRead(msg);
        } finally {
            this.networkNanos.add(System.nanoTime() - start);
        }
    }

    @Override
    public void write(ChannelHandlerContext ctx, Object msg, ChannelPromise promise) {
        if (msg instanceof ByteBuf buf) {
            this.bytesOut.add(buf.readableBytes());
        }
        ctx.write(msg, promise);
    }
}
