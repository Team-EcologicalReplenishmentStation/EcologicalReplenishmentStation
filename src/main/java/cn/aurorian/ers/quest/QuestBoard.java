package cn.aurorian.ers.quest;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.attachment.AttachmentSyncHandler;
import net.neoforged.neoforge.attachment.IAttachmentHolder;

/** Only the rows are persisted. The changed index applies to this update alone. */
public record QuestBoard(List<CreatureQuest> rows, int changedRow) {
    private static final int FULL = -1;

    public QuestBoard {
        rows = List.copyOf(rows);
    }

    public QuestBoard(List<CreatureQuest> rows) {
        this(rows, FULL);
    }

    QuestBoard replace(int row, CreatureQuest quest) {
        var updated = new ArrayList<>(rows);
        updated.set(row, quest);
        return new QuestBoard(updated, row);
    }

    public static final AttachmentSyncHandler<QuestBoard> SYNC = new AttachmentSyncHandler<>() {
        @Override
        public boolean sendToPlayer(IAttachmentHolder holder, ServerPlayer recipient) {
            return holder == recipient;
        }

        @Override
        public void write(RegistryFriendlyByteBuf buf, QuestBoard board, boolean initialSync) {
            int row = initialSync ? FULL : board.changedRow;
            buf.writeByte(row);
            if (row == FULL) CreatureQuest.STREAM_CODEC.encode(buf, board.rows);
            else CreatureQuest.ROW_CODEC.encode(buf, board.rows.get(row));
        }

        @Override
        public QuestBoard read(IAttachmentHolder holder, RegistryFriendlyByteBuf buf, QuestBoard previous) {
            int row = buf.readByte();
            if (row == FULL) return new QuestBoard(CreatureQuest.STREAM_CODEC.decode(buf));
            var quest = CreatureQuest.ROW_CODEC.decode(buf);
            // A delta arriving before the initial snapshot cannot populate a new client board.
            if (previous == null || row < 0 || row >= previous.rows.size()) return previous;
            return previous.replace(row, quest);
        }
    };
}
