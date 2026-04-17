package com.example.app.mapper;

import com.example.app.domain.User;
import org.apache.ibatis.annotations.Param;

import java.util.List;

// 사용자 조회 및 변경을 담당하는 MyBatis 매퍼이다.
public interface UserMapper {

    // 사용자 목록을 조회한다.
    List<User> findAll();

    // 사용자 한 명을 조회한다.
    User findById(@Param("id") Long id);

    // 이메일로 사용자를 조회한다.
    User findByEmail(@Param("email") String email);

    // 사용자를 등록한다.
    int insert(User user);

    // 사용자를 수정한다.
    int update(User user);

    // 사용자를 삭제한다.
    int deleteById(@Param("id") Long id);
}
