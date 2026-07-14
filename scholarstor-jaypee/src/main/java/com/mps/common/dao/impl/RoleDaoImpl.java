package com.mps.common.dao.impl;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import com.mps.common.dao.RoleDao;
import com.mps.common.model.Role;

@Repository("roleDao")
public class RoleDaoImpl extends GenericDaoImpl<Role, Long> implements RoleDao, RowMapper<Role> {
	public RoleDaoImpl() {
		super(Role.class);
	}

	@Override
	public String getTableName() {
		return "role";
	}

	@Override
	public String getPrimaryKey() {
		return "role_id";
	}

	@Override
	public String getFields() {
		return "parent_id,role_code,role_name,created_by,created_date,updated_by,updated_date,display_status";
	}

	@Override
	public String getAllFields() {
		return getPrimaryKey() + "," + getFields();
	}

	@Override
	public Role getRoleByName(String rolename) {
		List<Role> roles = getJDBC().query("select * from role where role_name = ?", this, rolename);
		if (roles == null || roles.isEmpty()) {
			return null;
		} else {
			return roles.get(0);
		}
	}

	@Override
	public Role getRoleByCode(String rolecode) {
		List<Role> roles = getJDBC().query("select * from role where role_code = ?", this, rolecode);
		if (roles == null || roles.isEmpty()) {
			return null;
		} else {
			return roles.get(0);
		}
	}

	@Override
	public void removeRole(String roleCode) {
		getJDBC().update("delete from role where role_code = ?", roleCode);
	}

	@Override
	public List<Role> getAll() {
		return getJDBC().query("select * from role order by role_name", this);
	}

	@Override
	public Role saveRole(Role role) throws DataAccessException {
		StringBuilder insertQuery = new StringBuilder();
		insertQuery.append("INSERT INTO role (role_name, role_code, display_status, created_by, updated_by) VALUES(?,?,?,?,?)");
		Object[] arguments = new Object[] { role.getRoleName(), role.getRoleCode(), role.getDisplayStatus(), role.getCreatedBy(), role.getUpdatedBy() };
		getJDBC().update(insertQuery.toString(), arguments);
		return role;
	}

	@Override
	public Role mapRow(ResultSet rs, int rowNum) throws SQLException {
		Role role = new Role();
		role.setRoleId(rs.getInt("role_id"));
		role.setPubId(rs.getInt("parent_id"));
		role.setRoleCode(rs.getString("role_code"));
		role.setRoleName(rs.getString("role_name"));
		role.setCreatedBy(rs.getInt("created_by"));
		role.setUpdatedBy(rs.getInt("updated_by"));
		role.setDisplayStatus(rs.getString("display_status"));
		return role;
	}
}
