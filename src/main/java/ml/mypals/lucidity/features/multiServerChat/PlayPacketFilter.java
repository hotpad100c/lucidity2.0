package ml.mypals.lucidity.features.multiServerChat;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import it.unimi.dsi.fastutil.ints.IntSet;
import net.minecraft.network.VarInt;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.atomic.LongAdder;

final class PlayPacketFilter extends ChannelInboundHandlerAdapter {
    final LongAdder passed = new LongAdder();
    final LongAdder dropped = new LongAdder();
    final LongAdder droppedBytes = new LongAdder();
    private volatile @Nullable IntSet allowed;

    void allow(@Nullable IntSet allowed) {
        this.allowed = allowed;
    }

    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) {
        IntSet allowed = this.allowed;
        if (allowed != null && msg instanceof ByteBuf buf && buf.isReadable()) {
            int start = buf.readerIndex();
            int id = VarInt.read(buf);
            buf.readerIndex(start);
            if (!allowed.contains(id)) {
                this.dropped.increment();
                this.droppedBytes.add(buf.readableBytes());
                buf.release();
                return;
            }
        }
        this.passed.increment();
        ctx.fireChannelRead(msg);
    }
}
