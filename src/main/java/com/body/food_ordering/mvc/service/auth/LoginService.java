package com.body.food_ordering.mvc.service.auth;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.body.food_ordering.database.Permission;
import com.body.food_ordering.database.Role;
import com.body.food_ordering.database.RolePermission;
import com.body.food_ordering.database.user.User;
import com.body.food_ordering.database.user.dto.UserLoginDTO;
import com.body.food_ordering.exception.BusinessException;
import com.body.food_ordering.mvc.mapper.PermissionMapper;
import com.body.food_ordering.mvc.mapper.RoleMapper;
import com.body.food_ordering.mvc.mapper.RolePermissionMapper;
import com.body.food_ordering.mvc.mapper.UserMapper;
import com.body.food_ordering.mvc.service.IService;
import com.body.food_ordering.result.ResultCode;
import com.body.food_ordering.utils.JwtUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
public class LoginService implements IService {
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private RoleMapper roleMapper;
    @Autowired
    private PermissionMapper permissionMapper;
    @Autowired
    private RolePermissionMapper rolePermissionMapper;

    @Autowired
    PasswordEncoder passwordEncoder;
    @Autowired
    private JwtUtil jwtUtil;
    public String login(UserLoginDTO userLoginDTO) {
        User user = userLoginDTO.toUser();

        //重新赋值user获取数据库中user的完整数据
        user = getUser(user);
        if(user==null){
            throw new BusinessException(ResultCode.EMAIL_PASSWORD_ERROR);
        }
        //查询authorities
        List<String> permissions = getPermissions(user);
        return jwtUtil.generateToken(user.getUserEmail(),user.getUserRole(),permissions);
    }


    public User getUser(User user){
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper();
        wrapper.eq(User::getUserEmail, user.getUserEmail());

        User dbUser = userMapper.selectOne(wrapper);
        if(dbUser==null || !passwordEncoder.matches(user.getUserPassword(),dbUser.getUserPassword())){
            return null;
        }

        return dbUser;
    }

    public Role getRole(User user){
        LambdaQueryWrapper<Role> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Role::getRoleName,user.getUserRole());
        return roleMapper.selectOne(wrapper);
    }

    public List<Integer> getPermissionId(Integer roleId){
        LambdaQueryWrapper<RolePermission> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RolePermission::getRoleId,roleId);
        List<RolePermission> list = rolePermissionMapper.selectList(wrapper);
        if(list.isEmpty()){

            throw new BusinessException(ResultCode.SYSTEM_ERROR);
        }
        List<Integer> permissionIds = new ArrayList<>();
        for (RolePermission rolePermission : list) {
            permissionIds.add(rolePermission.getPermissionId());
        }
        return permissionIds;
    }

    public List<String> getPermissionName(List<Integer> permissionIds){
        LambdaQueryWrapper<Permission> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(Permission::getPermissionId,permissionIds);
        List<Permission> list = permissionMapper.selectList(wrapper);
        if(list.isEmpty()){

            throw new BusinessException(ResultCode.SYSTEM_ERROR);
        }
        List<String> permissionName = new ArrayList<>();
        for (Permission permission : list) {
            permissionName.add(permission.getPermissionName());
        }
        return permissionName;
    }

    public List<String> getPermissions(User user){
        Role role = getRole(user);
        if(role==null){

            throw new BusinessException(ResultCode.SYSTEM_ERROR);
        }
        //根据role的id去role-permission表查询permission的id
        List<Integer> permissionIds = getPermissionId(role.getRoleId());
        //获得permissionName
        return getPermissionName(permissionIds);
    }
}
