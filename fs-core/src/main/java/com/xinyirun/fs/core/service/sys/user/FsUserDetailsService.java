package com.xinyirun.fs.core.service.sys.user;

import com.xinyirun.fs.bean.entity.master.user.MUserEntity;
import com.xinyirun.fs.core.mapper.master.user.MUserMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Spring Security 用户认证服务
 * 从 m_user 表加载用户，供 formLogin 密码验证使用
 */
@Slf4j
@Service
public class FsUserDetailsService implements UserDetailsService {

    @Autowired
    private MUserMapper mUserMapper;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        MUserEntity user = mUserMapper.getDataByName(username);

        if (user == null) {
            log.warn("用户不存在: {}", username);
            throw new UsernameNotFoundException("用户不存在！");
        }

        if (Boolean.TRUE.equals(user.getIs_lock())) {
            throw new org.springframework.security.authentication.LockedException("用户已被锁定！");
        }

        if (!Boolean.TRUE.equals(user.getIs_enable())) {
            throw new DisabledException("用户已被禁用！");
        }

        return new User(
                user.getLogin_name(),
                user.getPwd(),
                AuthorityUtils.createAuthorityList("ROLE_USER")
        );
    }
}
