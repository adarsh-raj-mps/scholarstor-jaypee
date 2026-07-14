package com.mps.common.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.mps.common.authentication.RoleManager;
import com.mps.common.dao.GenericDao;
import com.mps.common.dao.RoleDao;
import com.mps.common.model.Role;

/**
 * Implementation of RoleManager interface.
 * 
 * @author Deepak Garg
 */
@Service("roleManager")
public class RoleManagerImpl extends GenericManagerImpl<Role, Long> implements RoleManager {
	private final RoleDao roleDao;

	@Autowired
	public RoleManagerImpl(RoleDao roleDao) {
		super(roleDao);
		this.roleDao = roleDao;
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public List<Role> getRoles(Role role) {
		return getDao().getAll();
	}

	private GenericDao<Role, Long> getDao() {
		// TODO Auto-generated method stub
		return null;
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public Role getRole(String rolename) {
		return roleDao.getRoleByName(rolename);
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public Role getRoleCode(String rolecode) {
		return roleDao.getRoleByCode(rolecode);
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public Role saveRole(Role role) {
		return roleDao.saveRole(role);
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public void removeRole(String rolename) {
		roleDao.removeRole(rolename);
	}
}