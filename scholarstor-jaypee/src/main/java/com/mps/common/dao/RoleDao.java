package com.mps.common.dao;

import com.mps.common.model.Role;

/**
 * Role Data Access Object (DAO) interface.
 * 
 */
public interface RoleDao extends GenericDao<Role, Long> {
	/**
	 * Gets role information based on rolename
	 * 
	 * @param rolename
	 *            the rolename
	 * @return populated role object
	 */
	Role getRoleByName(String rolename);

	/**
	 * Gets role information based on rolecode
	 * 
	 * @param rolename
	 *            the rolecode
	 * @return populated role object
	 */

	Role getRoleByCode(String rolecode);

	/**
	 * Removes a role from the database by name
	 * 
	 * @param rolename
	 *            the role's rolename
	 */
	void removeRole(String rolename);

	/**
	 * Saves a Role.
	 * 
	 * @param role
	 *            the object to be saved
	 * @return the persisted Role object
	 */
	Role saveRole(Role role);
}
