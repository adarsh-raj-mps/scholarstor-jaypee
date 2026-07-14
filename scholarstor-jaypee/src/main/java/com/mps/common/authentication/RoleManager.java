package com.mps.common.authentication;

import java.util.List;

import com.mps.common.model.Role;

/**
 * Business Service Interface to handle communication between web and
 * persistence layer.
 * 
 */
public interface RoleManager extends GenericManager<Role, Long> {
	/**
	 * {@inheritDoc}
	 */
	List<Role> getRoles(Role role);

	/**
	 * {@inheritDoc}
	 */
	Role getRole(String rolename);

	/**
	 * {@inheritDoc}
	 */
	Role getRoleCode(String rolecode);

	/**
	 * {@inheritDoc}
	 */
	Role saveRole(Role role);

	/**
	 * {@inheritDoc}
	 */
	void removeRole(String rolename);
}
