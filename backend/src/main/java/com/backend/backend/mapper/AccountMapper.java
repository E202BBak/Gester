package com.backend.backend.mapper;

import com.backend.backend.Entity.Account;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface AccountMapper {

    List<Account> findAll();
    Account findById(@Param("id") Long id);
    Account findByEmail(@Param("email") String email);
    int insert(Account account);
    int update(Account account);
    int delete(@Param("id") Long id);
}
