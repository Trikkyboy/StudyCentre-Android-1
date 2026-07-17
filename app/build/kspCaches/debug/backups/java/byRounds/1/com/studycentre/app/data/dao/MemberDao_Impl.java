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
import com.studycentre.app.data.entities.Member;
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
public final class MemberDao_Impl implements MemberDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<Member> __insertionAdapterOfMember;

  private final EntityDeletionOrUpdateAdapter<Member> __deletionAdapterOfMember;

  private final EntityDeletionOrUpdateAdapter<Member> __updateAdapterOfMember;

  private final SharedSQLiteStatement __preparedStmtOfClearAll;

  public MemberDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfMember = new EntityInsertionAdapter<Member>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `members` (`id`,`name`,`phone`,`address`,`idProofNumber`,`photoPath`,`joinDate`,`shift`,`seatId`,`feePlan`,`monthlyFee`,`feeDueDate`,`pendingAmount`,`isActive`,`notes`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final Member entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getName());
        statement.bindString(3, entity.getPhone());
        statement.bindString(4, entity.getAddress());
        statement.bindString(5, entity.getIdProofNumber());
        if (entity.getPhotoPath() == null) {
          statement.bindNull(6);
        } else {
          statement.bindString(6, entity.getPhotoPath());
        }
        statement.bindLong(7, entity.getJoinDate());
        statement.bindString(8, entity.getShift());
        if (entity.getSeatId() == null) {
          statement.bindNull(9);
        } else {
          statement.bindLong(9, entity.getSeatId());
        }
        statement.bindString(10, entity.getFeePlan());
        statement.bindDouble(11, entity.getMonthlyFee());
        statement.bindLong(12, entity.getFeeDueDate());
        statement.bindDouble(13, entity.getPendingAmount());
        final int _tmp = entity.isActive() ? 1 : 0;
        statement.bindLong(14, _tmp);
        statement.bindString(15, entity.getNotes());
      }
    };
    this.__deletionAdapterOfMember = new EntityDeletionOrUpdateAdapter<Member>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `members` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final Member entity) {
        statement.bindLong(1, entity.getId());
      }
    };
    this.__updateAdapterOfMember = new EntityDeletionOrUpdateAdapter<Member>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `members` SET `id` = ?,`name` = ?,`phone` = ?,`address` = ?,`idProofNumber` = ?,`photoPath` = ?,`joinDate` = ?,`shift` = ?,`seatId` = ?,`feePlan` = ?,`monthlyFee` = ?,`feeDueDate` = ?,`pendingAmount` = ?,`isActive` = ?,`notes` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final Member entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getName());
        statement.bindString(3, entity.getPhone());
        statement.bindString(4, entity.getAddress());
        statement.bindString(5, entity.getIdProofNumber());
        if (entity.getPhotoPath() == null) {
          statement.bindNull(6);
        } else {
          statement.bindString(6, entity.getPhotoPath());
        }
        statement.bindLong(7, entity.getJoinDate());
        statement.bindString(8, entity.getShift());
        if (entity.getSeatId() == null) {
          statement.bindNull(9);
        } else {
          statement.bindLong(9, entity.getSeatId());
        }
        statement.bindString(10, entity.getFeePlan());
        statement.bindDouble(11, entity.getMonthlyFee());
        statement.bindLong(12, entity.getFeeDueDate());
        statement.bindDouble(13, entity.getPendingAmount());
        final int _tmp = entity.isActive() ? 1 : 0;
        statement.bindLong(14, _tmp);
        statement.bindString(15, entity.getNotes());
        statement.bindLong(16, entity.getId());
      }
    };
    this.__preparedStmtOfClearAll = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM members";
        return _query;
      }
    };
  }

  @Override
  public Object insertMember(final Member member, final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfMember.insertAndReturnId(member);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object insertAll(final List<Member> members,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfMember.insert(members);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteMember(final Member member, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __deletionAdapterOfMember.handle(member);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object updateMember(final Member member, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfMember.handle(member);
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
  public Flow<List<Member>> getAllMembers() {
    final String _sql = "SELECT * FROM members ORDER BY name ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"members"}, new Callable<List<Member>>() {
      @Override
      @NonNull
      public List<Member> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfPhone = CursorUtil.getColumnIndexOrThrow(_cursor, "phone");
          final int _cursorIndexOfAddress = CursorUtil.getColumnIndexOrThrow(_cursor, "address");
          final int _cursorIndexOfIdProofNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "idProofNumber");
          final int _cursorIndexOfPhotoPath = CursorUtil.getColumnIndexOrThrow(_cursor, "photoPath");
          final int _cursorIndexOfJoinDate = CursorUtil.getColumnIndexOrThrow(_cursor, "joinDate");
          final int _cursorIndexOfShift = CursorUtil.getColumnIndexOrThrow(_cursor, "shift");
          final int _cursorIndexOfSeatId = CursorUtil.getColumnIndexOrThrow(_cursor, "seatId");
          final int _cursorIndexOfFeePlan = CursorUtil.getColumnIndexOrThrow(_cursor, "feePlan");
          final int _cursorIndexOfMonthlyFee = CursorUtil.getColumnIndexOrThrow(_cursor, "monthlyFee");
          final int _cursorIndexOfFeeDueDate = CursorUtil.getColumnIndexOrThrow(_cursor, "feeDueDate");
          final int _cursorIndexOfPendingAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "pendingAmount");
          final int _cursorIndexOfIsActive = CursorUtil.getColumnIndexOrThrow(_cursor, "isActive");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final List<Member> _result = new ArrayList<Member>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Member _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpPhone;
            _tmpPhone = _cursor.getString(_cursorIndexOfPhone);
            final String _tmpAddress;
            _tmpAddress = _cursor.getString(_cursorIndexOfAddress);
            final String _tmpIdProofNumber;
            _tmpIdProofNumber = _cursor.getString(_cursorIndexOfIdProofNumber);
            final String _tmpPhotoPath;
            if (_cursor.isNull(_cursorIndexOfPhotoPath)) {
              _tmpPhotoPath = null;
            } else {
              _tmpPhotoPath = _cursor.getString(_cursorIndexOfPhotoPath);
            }
            final long _tmpJoinDate;
            _tmpJoinDate = _cursor.getLong(_cursorIndexOfJoinDate);
            final String _tmpShift;
            _tmpShift = _cursor.getString(_cursorIndexOfShift);
            final Long _tmpSeatId;
            if (_cursor.isNull(_cursorIndexOfSeatId)) {
              _tmpSeatId = null;
            } else {
              _tmpSeatId = _cursor.getLong(_cursorIndexOfSeatId);
            }
            final String _tmpFeePlan;
            _tmpFeePlan = _cursor.getString(_cursorIndexOfFeePlan);
            final double _tmpMonthlyFee;
            _tmpMonthlyFee = _cursor.getDouble(_cursorIndexOfMonthlyFee);
            final long _tmpFeeDueDate;
            _tmpFeeDueDate = _cursor.getLong(_cursorIndexOfFeeDueDate);
            final double _tmpPendingAmount;
            _tmpPendingAmount = _cursor.getDouble(_cursorIndexOfPendingAmount);
            final boolean _tmpIsActive;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsActive);
            _tmpIsActive = _tmp != 0;
            final String _tmpNotes;
            _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            _item = new Member(_tmpId,_tmpName,_tmpPhone,_tmpAddress,_tmpIdProofNumber,_tmpPhotoPath,_tmpJoinDate,_tmpShift,_tmpSeatId,_tmpFeePlan,_tmpMonthlyFee,_tmpFeeDueDate,_tmpPendingAmount,_tmpIsActive,_tmpNotes);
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
  public Flow<List<Member>> getActiveMembers() {
    final String _sql = "SELECT * FROM members WHERE isActive = 1 ORDER BY name ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"members"}, new Callable<List<Member>>() {
      @Override
      @NonNull
      public List<Member> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfPhone = CursorUtil.getColumnIndexOrThrow(_cursor, "phone");
          final int _cursorIndexOfAddress = CursorUtil.getColumnIndexOrThrow(_cursor, "address");
          final int _cursorIndexOfIdProofNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "idProofNumber");
          final int _cursorIndexOfPhotoPath = CursorUtil.getColumnIndexOrThrow(_cursor, "photoPath");
          final int _cursorIndexOfJoinDate = CursorUtil.getColumnIndexOrThrow(_cursor, "joinDate");
          final int _cursorIndexOfShift = CursorUtil.getColumnIndexOrThrow(_cursor, "shift");
          final int _cursorIndexOfSeatId = CursorUtil.getColumnIndexOrThrow(_cursor, "seatId");
          final int _cursorIndexOfFeePlan = CursorUtil.getColumnIndexOrThrow(_cursor, "feePlan");
          final int _cursorIndexOfMonthlyFee = CursorUtil.getColumnIndexOrThrow(_cursor, "monthlyFee");
          final int _cursorIndexOfFeeDueDate = CursorUtil.getColumnIndexOrThrow(_cursor, "feeDueDate");
          final int _cursorIndexOfPendingAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "pendingAmount");
          final int _cursorIndexOfIsActive = CursorUtil.getColumnIndexOrThrow(_cursor, "isActive");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final List<Member> _result = new ArrayList<Member>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Member _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpPhone;
            _tmpPhone = _cursor.getString(_cursorIndexOfPhone);
            final String _tmpAddress;
            _tmpAddress = _cursor.getString(_cursorIndexOfAddress);
            final String _tmpIdProofNumber;
            _tmpIdProofNumber = _cursor.getString(_cursorIndexOfIdProofNumber);
            final String _tmpPhotoPath;
            if (_cursor.isNull(_cursorIndexOfPhotoPath)) {
              _tmpPhotoPath = null;
            } else {
              _tmpPhotoPath = _cursor.getString(_cursorIndexOfPhotoPath);
            }
            final long _tmpJoinDate;
            _tmpJoinDate = _cursor.getLong(_cursorIndexOfJoinDate);
            final String _tmpShift;
            _tmpShift = _cursor.getString(_cursorIndexOfShift);
            final Long _tmpSeatId;
            if (_cursor.isNull(_cursorIndexOfSeatId)) {
              _tmpSeatId = null;
            } else {
              _tmpSeatId = _cursor.getLong(_cursorIndexOfSeatId);
            }
            final String _tmpFeePlan;
            _tmpFeePlan = _cursor.getString(_cursorIndexOfFeePlan);
            final double _tmpMonthlyFee;
            _tmpMonthlyFee = _cursor.getDouble(_cursorIndexOfMonthlyFee);
            final long _tmpFeeDueDate;
            _tmpFeeDueDate = _cursor.getLong(_cursorIndexOfFeeDueDate);
            final double _tmpPendingAmount;
            _tmpPendingAmount = _cursor.getDouble(_cursorIndexOfPendingAmount);
            final boolean _tmpIsActive;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsActive);
            _tmpIsActive = _tmp != 0;
            final String _tmpNotes;
            _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            _item = new Member(_tmpId,_tmpName,_tmpPhone,_tmpAddress,_tmpIdProofNumber,_tmpPhotoPath,_tmpJoinDate,_tmpShift,_tmpSeatId,_tmpFeePlan,_tmpMonthlyFee,_tmpFeeDueDate,_tmpPendingAmount,_tmpIsActive,_tmpNotes);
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
  public Object getMemberById(final long id, final Continuation<? super Member> $completion) {
    final String _sql = "SELECT * FROM members WHERE id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, id);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Member>() {
      @Override
      @Nullable
      public Member call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfPhone = CursorUtil.getColumnIndexOrThrow(_cursor, "phone");
          final int _cursorIndexOfAddress = CursorUtil.getColumnIndexOrThrow(_cursor, "address");
          final int _cursorIndexOfIdProofNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "idProofNumber");
          final int _cursorIndexOfPhotoPath = CursorUtil.getColumnIndexOrThrow(_cursor, "photoPath");
          final int _cursorIndexOfJoinDate = CursorUtil.getColumnIndexOrThrow(_cursor, "joinDate");
          final int _cursorIndexOfShift = CursorUtil.getColumnIndexOrThrow(_cursor, "shift");
          final int _cursorIndexOfSeatId = CursorUtil.getColumnIndexOrThrow(_cursor, "seatId");
          final int _cursorIndexOfFeePlan = CursorUtil.getColumnIndexOrThrow(_cursor, "feePlan");
          final int _cursorIndexOfMonthlyFee = CursorUtil.getColumnIndexOrThrow(_cursor, "monthlyFee");
          final int _cursorIndexOfFeeDueDate = CursorUtil.getColumnIndexOrThrow(_cursor, "feeDueDate");
          final int _cursorIndexOfPendingAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "pendingAmount");
          final int _cursorIndexOfIsActive = CursorUtil.getColumnIndexOrThrow(_cursor, "isActive");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final Member _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpPhone;
            _tmpPhone = _cursor.getString(_cursorIndexOfPhone);
            final String _tmpAddress;
            _tmpAddress = _cursor.getString(_cursorIndexOfAddress);
            final String _tmpIdProofNumber;
            _tmpIdProofNumber = _cursor.getString(_cursorIndexOfIdProofNumber);
            final String _tmpPhotoPath;
            if (_cursor.isNull(_cursorIndexOfPhotoPath)) {
              _tmpPhotoPath = null;
            } else {
              _tmpPhotoPath = _cursor.getString(_cursorIndexOfPhotoPath);
            }
            final long _tmpJoinDate;
            _tmpJoinDate = _cursor.getLong(_cursorIndexOfJoinDate);
            final String _tmpShift;
            _tmpShift = _cursor.getString(_cursorIndexOfShift);
            final Long _tmpSeatId;
            if (_cursor.isNull(_cursorIndexOfSeatId)) {
              _tmpSeatId = null;
            } else {
              _tmpSeatId = _cursor.getLong(_cursorIndexOfSeatId);
            }
            final String _tmpFeePlan;
            _tmpFeePlan = _cursor.getString(_cursorIndexOfFeePlan);
            final double _tmpMonthlyFee;
            _tmpMonthlyFee = _cursor.getDouble(_cursorIndexOfMonthlyFee);
            final long _tmpFeeDueDate;
            _tmpFeeDueDate = _cursor.getLong(_cursorIndexOfFeeDueDate);
            final double _tmpPendingAmount;
            _tmpPendingAmount = _cursor.getDouble(_cursorIndexOfPendingAmount);
            final boolean _tmpIsActive;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsActive);
            _tmpIsActive = _tmp != 0;
            final String _tmpNotes;
            _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            _result = new Member(_tmpId,_tmpName,_tmpPhone,_tmpAddress,_tmpIdProofNumber,_tmpPhotoPath,_tmpJoinDate,_tmpShift,_tmpSeatId,_tmpFeePlan,_tmpMonthlyFee,_tmpFeeDueDate,_tmpPendingAmount,_tmpIsActive,_tmpNotes);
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

  @Override
  public Flow<List<Member>> searchMembers(final String query) {
    final String _sql = "SELECT * FROM members WHERE name LIKE '%' || ? || '%' OR phone LIKE '%' || ? || '%'";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    _statement.bindString(_argIndex, query);
    _argIndex = 2;
    _statement.bindString(_argIndex, query);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"members"}, new Callable<List<Member>>() {
      @Override
      @NonNull
      public List<Member> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfPhone = CursorUtil.getColumnIndexOrThrow(_cursor, "phone");
          final int _cursorIndexOfAddress = CursorUtil.getColumnIndexOrThrow(_cursor, "address");
          final int _cursorIndexOfIdProofNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "idProofNumber");
          final int _cursorIndexOfPhotoPath = CursorUtil.getColumnIndexOrThrow(_cursor, "photoPath");
          final int _cursorIndexOfJoinDate = CursorUtil.getColumnIndexOrThrow(_cursor, "joinDate");
          final int _cursorIndexOfShift = CursorUtil.getColumnIndexOrThrow(_cursor, "shift");
          final int _cursorIndexOfSeatId = CursorUtil.getColumnIndexOrThrow(_cursor, "seatId");
          final int _cursorIndexOfFeePlan = CursorUtil.getColumnIndexOrThrow(_cursor, "feePlan");
          final int _cursorIndexOfMonthlyFee = CursorUtil.getColumnIndexOrThrow(_cursor, "monthlyFee");
          final int _cursorIndexOfFeeDueDate = CursorUtil.getColumnIndexOrThrow(_cursor, "feeDueDate");
          final int _cursorIndexOfPendingAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "pendingAmount");
          final int _cursorIndexOfIsActive = CursorUtil.getColumnIndexOrThrow(_cursor, "isActive");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final List<Member> _result = new ArrayList<Member>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Member _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpPhone;
            _tmpPhone = _cursor.getString(_cursorIndexOfPhone);
            final String _tmpAddress;
            _tmpAddress = _cursor.getString(_cursorIndexOfAddress);
            final String _tmpIdProofNumber;
            _tmpIdProofNumber = _cursor.getString(_cursorIndexOfIdProofNumber);
            final String _tmpPhotoPath;
            if (_cursor.isNull(_cursorIndexOfPhotoPath)) {
              _tmpPhotoPath = null;
            } else {
              _tmpPhotoPath = _cursor.getString(_cursorIndexOfPhotoPath);
            }
            final long _tmpJoinDate;
            _tmpJoinDate = _cursor.getLong(_cursorIndexOfJoinDate);
            final String _tmpShift;
            _tmpShift = _cursor.getString(_cursorIndexOfShift);
            final Long _tmpSeatId;
            if (_cursor.isNull(_cursorIndexOfSeatId)) {
              _tmpSeatId = null;
            } else {
              _tmpSeatId = _cursor.getLong(_cursorIndexOfSeatId);
            }
            final String _tmpFeePlan;
            _tmpFeePlan = _cursor.getString(_cursorIndexOfFeePlan);
            final double _tmpMonthlyFee;
            _tmpMonthlyFee = _cursor.getDouble(_cursorIndexOfMonthlyFee);
            final long _tmpFeeDueDate;
            _tmpFeeDueDate = _cursor.getLong(_cursorIndexOfFeeDueDate);
            final double _tmpPendingAmount;
            _tmpPendingAmount = _cursor.getDouble(_cursorIndexOfPendingAmount);
            final boolean _tmpIsActive;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsActive);
            _tmpIsActive = _tmp != 0;
            final String _tmpNotes;
            _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            _item = new Member(_tmpId,_tmpName,_tmpPhone,_tmpAddress,_tmpIdProofNumber,_tmpPhotoPath,_tmpJoinDate,_tmpShift,_tmpSeatId,_tmpFeePlan,_tmpMonthlyFee,_tmpFeeDueDate,_tmpPendingAmount,_tmpIsActive,_tmpNotes);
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
  public Flow<List<Member>> getMembersWithDuesBefore(final long now) {
    final String _sql = "SELECT * FROM members WHERE feeDueDate < ? AND isActive = 1 ORDER BY feeDueDate ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, now);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"members"}, new Callable<List<Member>>() {
      @Override
      @NonNull
      public List<Member> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfPhone = CursorUtil.getColumnIndexOrThrow(_cursor, "phone");
          final int _cursorIndexOfAddress = CursorUtil.getColumnIndexOrThrow(_cursor, "address");
          final int _cursorIndexOfIdProofNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "idProofNumber");
          final int _cursorIndexOfPhotoPath = CursorUtil.getColumnIndexOrThrow(_cursor, "photoPath");
          final int _cursorIndexOfJoinDate = CursorUtil.getColumnIndexOrThrow(_cursor, "joinDate");
          final int _cursorIndexOfShift = CursorUtil.getColumnIndexOrThrow(_cursor, "shift");
          final int _cursorIndexOfSeatId = CursorUtil.getColumnIndexOrThrow(_cursor, "seatId");
          final int _cursorIndexOfFeePlan = CursorUtil.getColumnIndexOrThrow(_cursor, "feePlan");
          final int _cursorIndexOfMonthlyFee = CursorUtil.getColumnIndexOrThrow(_cursor, "monthlyFee");
          final int _cursorIndexOfFeeDueDate = CursorUtil.getColumnIndexOrThrow(_cursor, "feeDueDate");
          final int _cursorIndexOfPendingAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "pendingAmount");
          final int _cursorIndexOfIsActive = CursorUtil.getColumnIndexOrThrow(_cursor, "isActive");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final List<Member> _result = new ArrayList<Member>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Member _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpPhone;
            _tmpPhone = _cursor.getString(_cursorIndexOfPhone);
            final String _tmpAddress;
            _tmpAddress = _cursor.getString(_cursorIndexOfAddress);
            final String _tmpIdProofNumber;
            _tmpIdProofNumber = _cursor.getString(_cursorIndexOfIdProofNumber);
            final String _tmpPhotoPath;
            if (_cursor.isNull(_cursorIndexOfPhotoPath)) {
              _tmpPhotoPath = null;
            } else {
              _tmpPhotoPath = _cursor.getString(_cursorIndexOfPhotoPath);
            }
            final long _tmpJoinDate;
            _tmpJoinDate = _cursor.getLong(_cursorIndexOfJoinDate);
            final String _tmpShift;
            _tmpShift = _cursor.getString(_cursorIndexOfShift);
            final Long _tmpSeatId;
            if (_cursor.isNull(_cursorIndexOfSeatId)) {
              _tmpSeatId = null;
            } else {
              _tmpSeatId = _cursor.getLong(_cursorIndexOfSeatId);
            }
            final String _tmpFeePlan;
            _tmpFeePlan = _cursor.getString(_cursorIndexOfFeePlan);
            final double _tmpMonthlyFee;
            _tmpMonthlyFee = _cursor.getDouble(_cursorIndexOfMonthlyFee);
            final long _tmpFeeDueDate;
            _tmpFeeDueDate = _cursor.getLong(_cursorIndexOfFeeDueDate);
            final double _tmpPendingAmount;
            _tmpPendingAmount = _cursor.getDouble(_cursorIndexOfPendingAmount);
            final boolean _tmpIsActive;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsActive);
            _tmpIsActive = _tmp != 0;
            final String _tmpNotes;
            _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            _item = new Member(_tmpId,_tmpName,_tmpPhone,_tmpAddress,_tmpIdProofNumber,_tmpPhotoPath,_tmpJoinDate,_tmpShift,_tmpSeatId,_tmpFeePlan,_tmpMonthlyFee,_tmpFeeDueDate,_tmpPendingAmount,_tmpIsActive,_tmpNotes);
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

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
