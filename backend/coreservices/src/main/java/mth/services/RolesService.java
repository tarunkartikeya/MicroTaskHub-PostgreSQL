package mth.services;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import mth.models.Menus;
import mth.models.Roles;
import mth.repository.MenusRepository;
import mth.repository.RolesRepository;

@Service
public class RolesService {
	@Autowired
	RolesRepository RR;

	@Autowired
	MenusRepository MR;

	@PersistenceContext
	EntityManager entityManager;

	public Object getRoles() {
		Map<String, Object> response = new HashMap<>();
		try {
			response.put("code", 200);
			response.put("roles", RR.findAll());
		} catch(Exception e) {
			response.put("code", 500);
			response.put("message", e.getMessage());
		}
		return response;
	}

	public Object getMenus() {
		Map<String, Object> response = new HashMap<>();
		try {
			response.put("code", 200);
			response.put("menus", MR.findAll());
		} catch(Exception e) {
			response.put("code", 500);
			response.put("message", e.getMessage());
		}
		return response;
	}

	public Object getRoleMenus(Long role) {
		Map<String, Object> response = new HashMap<>();
		try {
			@SuppressWarnings("unchecked")
			List<Object> mids = entityManager
				.createNativeQuery("select mid from rolesmapping where role = :role")
				.setParameter("role", role)
				.getResultList();

			response.put("code", 200);
			response.put("mids", mids);
		} catch(Exception e) {
			response.put("code", 500);
			response.put("message", e.getMessage());
		}
		return response;
	}

	public Object addRole(Map<String, Object> data) {
		Map<String, Object> response = new HashMap<>();
		try {
			String rolename = data.get("rolename").toString();
			Long maxRole = RR.getMaxRole();
			Roles R = new Roles();
			R.setRole(maxRole == null ? 1 : maxRole + 1);
			R.setRolename(rolename);
			RR.save(R);

			response.put("code", 200);
			response.put("message", "Role has been added.");
			response.put("role", R.getRole());
			response.put("rolename", R.getRolename());
		} catch(Exception e) {
			response.put("code", 500);
			response.put("message", e.getMessage());
		}
		return response;
	}

	public Object addMenu(Map<String, Object> data) {
		Map<String, Object> response = new HashMap<>();
		try {
			String menu = data.get("menu").toString();
			Long maxMid = MR.getMaxMid();
			Menus M = new Menus();
			M.setMid(maxMid == null ? 1 : maxMid + 1);
			M.setMenu(menu);
			M.setIcon("dashboard.png");
			MR.save(M);

			response.put("code", 200);
			response.put("message", "Menu has been added.");
			response.put("mid", M.getMid());
			response.put("menu", M.getMenu());
			response.put("icon", M.getIcon());
		} catch(Exception e) {
			response.put("code", 500);
			response.put("message", e.getMessage());
		}
		return response;
	}

	@Transactional
	public Object mapRoleMenus(Map<String, Object> data) {
		Map<String, Object> response = new HashMap<>();
		try {
			Long role = Long.valueOf(data.get("role").toString());
			List<?> mids = (List<?>) data.get("mids");

			entityManager.createNativeQuery("delete from rolesmapping where role = :role")
				.setParameter("role", role)
				.executeUpdate();

			for(Object mid : mids) {
				entityManager.createNativeQuery("insert into rolesmapping (mid, role) values (:mid, :role)")
					.setParameter("mid", Long.valueOf(mid.toString()))
					.setParameter("role", role)
					.executeUpdate();
			}

			response.put("code", 200);
			response.put("message", "Menus have been mapped to role.");
		} catch(Exception e) {
			response.put("code", 500);
			response.put("message", e.getMessage());
		}
		return response;
	}
}
