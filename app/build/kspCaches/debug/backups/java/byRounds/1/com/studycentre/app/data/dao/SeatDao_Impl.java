package com.studycentre.app.data.dao;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityDeletionOrUpdateAdapter;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.studycentre.app.data.entities.Seat;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Long;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import javax.annotation.processing.Generated;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlinx.coroutines.flow.Flow;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class SeatDao_Impl implements SeatDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<Seat> __insertionAdapterOfSeat;

  private final EntityDeletionOrUpdateAdapter<Seat> __deletionAdapterOfSeat;

  private final EntityDeletionOrUpdateAdapter<Seat> __updateAdapterOfSeat;

  private final SharedSQLiteStatement __preparedStmtOfClearAll;

  public SeatDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfSeat = new EntityInsertionAdapter<Seat>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `seats` (`id`,`seatNumber`,`hasLocker`,`isOccupied`,`occupiedByMemberId`,`shift`) VALUES (nullif(?, 0),?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final Seat entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getSeatNumber());
        final int _tmp = entity.getHasLocker() ? 1 : 0;
        statement.bindLong(3, _tmp);
        final int _tmp_1 = entity.isOccupied() ? 1 : 0;
        statement.bindLong(4, _tmp_1);
        if (entity.getOccupiedByMemberId() == null) {
          statement.bindNull(5);
        } else {
          statement.bindLong(5, entity.getOccupiedByMemberId());
        }
        statement.bindString(6, entity.getShift());
      }
    };
    this.__deletionAdapterOfSeat = new EntityDeletionOrUpdateAdapter<Seat>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `seats` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final Seat entity) {
        statement.bindLong(1, entity.getId());
      }
    };
    this.__updateAdapterOfSeat = new EntityDeletionOrUpdateAdapter<Seat>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `seats` SET `id` = ?,`seatNumber` = ?,`hasLocker` = ?,`isOccupied` = ?,`occupiedByMemberId` = ?,`shift` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final Seat entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getSeatNumber());
        final int _tmp = entity.getHasLocker() ? 1 : 0;
        statement.bindLong(3, _tmp);
        final int _tmp_1 = entity.isOccupied() ? 1 : 0;
        statement.bindLong(4, _tmp_1);
        if (entity.getOccupiedByMemberId() == null) {
          statement.bindNull(5);
        } else {
          statement.bindLong(5, entity.getOccupiedByMemberId());
        }
        statement.bindString(6, entity.getShift());
        statement.bindLong(7, entity.getId());
      }
    };
    this.__preparedStmtOfClearAll = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM seats";
        return _query;
      }
    };
  }

  @Override
  public Object insertSeat(final Seat seat, final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfSeat.insertAndReturnId(seat);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object insertAll(final List<Seat> seats, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfSeat.insert(seats);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteSeat(final Seat seat, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __deletionAdapterOfSeat.handle(seat);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object updateSeat(final Seat seat, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfSeat.handle(seat);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object clearAll(final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfClearAll.acquire();
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfClearAll.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<Seat>> getAllSeats() {
    final String _sql = "SELECT * FROM seats ORDER BY seatNumber ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"seats"}, new Callable<List<Seat>>() {
      @Override
      @NonNull
      public List<Seat> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfSeatNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "seatNumber");
          final int _cursorIndexOfHasLocker = CursorUtil.getColumnIndexOrThrow(_cursor, "hasLocker");
          final int _cursorIndexOfIsOccupied = CursorUtil.getColumnIndexOrThrow(_cursor, "isOccupied");
          final int _cursorIndexOfOccupiedByMemberId = CursorUtil.getColumnIndexOrThrow(_cursor, "occupiedByMemberId");
          final int _cursorIndexOfShift = CursorUtil.getColumnIndexOrThrow(_cursor, "shift");
          final List<Seat> _result = new ArrayList<Seat>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Seat _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpSeatNumber;
            _tmpSeatNumber = _cursor.getString(_cursorIndexOfSeatNumber);
            final boolean _tmpHasLocker;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfHasLocker);
            _tmpHasLocker = _tmp != 0;
            final boolean _tmpIsOccupied;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfIsOccupied);
            _tmpIsOccupied = _tmp_1 != 0;
            final Long _tmpOccupiedByMemberId;
            if (_cursor.isNull(_cursorIndexOfOccupiedByMemberId)) {
              _tmpOccupiedByMemberId = null;
            } else {
              _tmpOccupiedByMemberId = _cursor.getLong(_cursorIndexOfOccupiedByMemberId);
            }
            final String _tmpShift;
            _tmpShift = _cursor.getString(_cursorIndexOfShift);
            _item = new Seat(_tmpId,_tmpSeatNumber,_tmpHasLocker,_tmpIsOccupied,_tmpOccupiedByMemberId,_tmpShift);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<List<Seat>> getFreeSeats() {
    final String _sql = "SELECT * FROM seats WHERE isOccupied = 0 ORDER BY seatNumber ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"seats"}, new Callable<List<Seat>>() {
      @Override
      @NonNull
      public List<Seat> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfSeatNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "seatNumber");
          final int _cursorIndexOfHasLocker = CursorUtil.getColumnIndexOrThrow(_cursor, "hasLocker");
          final int _cursorIndexOfIsOccupied = CursorUtil.getColumnIndexOrThrow(_cursor, "isOccupied");
          final int _cursorIndexOfOccupiedByMemberId = CursorUtil.getColumnIndexOrThrow(_cursor, "occupiedByMemberId");
          final int _cursorIndexOfShift = CursorUtil.getColumnIndexOrThrow(_cursor, "shift");
          final List<Seat> _result = new ArrayList<Seat>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Seat _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpSeatNumber;
            _tmpSeatNumber = _cursor.getString(_cursorIndexOfSeatNumber);
            final boolean _tmpHasLocker;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfHasLocker);
            _tmpHasLocker = _tmp != 0;
            final boolean _tmpIsOccupied;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfIsOccupied);
            _tmpIsOccupied = _tmp_1 != 0;
            final Long _tmpOccupiedByMemberId;
            if (_cursor.isNull(_cursorIndexOfOccupiedByMemberId)) {
              _tmpOccupiedByMemberId = null;
            } else {
              _tmpOccupiedByMemberId = _cursor.getLong(_cursorIndexOfOccupiedByMemberId);
            }
            final String _tmpShift;
            _tmpShift = _cursor.getString(_cursorIndexOfShift);
            _item = new Seat(_tmpId,_tmpSeatNumber,_tmpHasLocker,_tmpIsOccupied,_tmpOccupiedByMemberId,_tmpShift);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Object getSeatById(final long id, final Continuation<? super Seat> $completion) {
    final String _sql = "SELECT * FROM seats WHERE id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, id);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Seat>() {
      @Override
      @Nullable
      public Seat call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfSeatNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "seatNumber");
          final int _cursorIndexOfHasLocker = CursorUtil.getColumnIndexOrThrow(_cursor, "hasLocker");
          final int _cursorIndexOfIsOccupied = CursorUtil.getColumnIndexOrThrow(_cursor, "isOccupied");
          final int _cursorIndexOfOccupiedByMemberId = CursorUtil.getColumnIndexOrThrow(_cursor, "occupiedByMemberId");
          final int _cursorIndexOfShift = CursorUtil.getColumnIndexOrThrow(_cursor, "shift");
          final Seat _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpSeatNumber;
            _tmpSeatNumber = _cursor.getString(_cursorIndexOfSeatNumber);
            final boolean _tmpHasLocker;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfHasLocker);
            _tmpHasLocker = _tmp != 0;
            final boolean _tmpIsOccupied;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfIsOccupied);
            _tmpIsOccupied = _tmp_1 != 0;
            final Long _tmpOccupiedByMemberId;
            if (_cursor.isNull(_cursorIndexOfOccupiedByMemberId)) {
              _tmpOccupiedByMemberId = null;
            } else {
              _tmpOccupiedByMemberId = _cursor.getLong(_cursorIndexOfOccupiedByMemberId);
            }
            final String _tmpShift;
            _tmpShift = _cursor.getString(_cursorIndexOfShift);
            _result = new Seat(_tmpId,_tmpSeatNumber,_tmpHasLocker,_tmpIsOccupied,_tmpOccupiedByMemberId,_tmpShift);
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
