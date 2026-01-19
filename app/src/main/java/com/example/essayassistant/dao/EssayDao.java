package com.example.essayassistant.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;

import com.example.essayassistant.model.EssayRecord;

import java.util.List;

@Dao
public interface EssayDao {

    @Insert
    long insert(EssayRecord record);

    @Delete
    void delete(EssayRecord record);

    @Query("DELETE FROM essay_records")
    void deleteAll();

    @Query("SELECT * FROM essay_records ORDER BY created_at DESC")
    List<EssayRecord> getAllOrderByTimeDesc();

    @Query("SELECT * FROM essay_records WHERE essay_type = :type ORDER BY created_at DESC")
    List<EssayRecord> getByTypeOrderByTimeDesc(int type);

    @Query("SELECT * FROM essay_records WHERE id = :id LIMIT 1")
    EssayRecord getById(long id);
}

