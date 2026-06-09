package mth.services;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import mth.models.Users;
import mth.repository.UsersRepository;

@Service
public class UsersService {

	@Autowired
	UsersRepository UR;

	@Autowired
	JwtService JWT;

	// ================= SIGNUP =================

	public Object signup(Users U)
	{
		Map<String, Object> response =
				new HashMap<>();

		try
		{
			Object id =
					UR.checkByEmail(U.getEmail());

			if(id != null)
			{
				response.put("code", 501);

				response.put(
						"message",
						"Email ID already registered"
				);
			}
			else
			{
				// Role comes from frontend

				U.setStatus(1);

				UR.save(U);

				response.put("code", 200);

				response.put(
						"message",
						"User account has been created."
				);
			}
		}
		catch(Exception e)
		{
			response.put("code", 500);

			response.put(
					"message",
					e.getMessage()
			);
		}

		return response;
	}

	// ================= SIGNIN =================

	public Object signin(Map<String, Object> data)
	{
		Map<String, Object> response =
				new HashMap<>();

		try
		{
			Users U =
					UR.findByCredentials(
							data.get("username")
									.toString(),

							data.get("password")
									.toString()
					);

			if(U != null)
			{
				if(U.getStatus() != 1)
				{
					response.put("code", 403);

					response.put(
							"message",
							"Your account is inactive. Please contact admin."
					);

					return response;
				}

				String jwt = JWT.generateJWT(
						data.get("username"),
						U.getRole()
					).toString();

				U.setToken(jwt);
				UR.save(U);

				response.put("code", 200);

				response.put(
					"jwt",
					jwt
				);
			}
			else
			{
				response.put("code", 404);

				response.put(
					"message",
					"Invalid Credentials!"
				);
			}
		}
		catch(Exception e)
		{
			response.put("code", 500);

			response.put(
				"message",
				e.getMessage()
			);
		}

		return response;
	}

	// ================= USER INFO =================

	public Object uinfo(String token)
	{
		Map<String, Object> response =
				new HashMap<>();

		try
		{
			Map<String, Object> payload =
					JWT.validateJWT(token);

			String email =
					(String) payload.get("username");

			Users U =
					(Users) UR.findByEmail(email);

			if (U == null || U.getToken() == null || !U.getToken().equals(token)) {
				throw new Exception("Invalid Token!");
			}

			List<Object> menuList =
				UR.getMenus(
					Long.valueOf(U.getRole())
				);

			response.put("code", 200);

			response.put(
				"fullname",
				U.getFullname()
			);

			response.put(
				"email",
				U.getEmail()
			);

			response.put(
				"username",
				U.getEmail()
			);

			response.put(
				"phone",
				U.getPhone()
			);

			response.put(
				"role",
				U.getRole()
			);

			response.put(
				"menulist",
				menuList
			);
		}
		catch(Exception e)
		{
			response.put("code", 500);

			response.put(
					"message",
					e.getMessage()
			);
		}

		return response;
	}

	// ================= LIST USERS =================

	public Object listusers()
	{
		Map<String, Object> response =
				new HashMap<>();

		try
		{
			List<Users> users = UR.findAll();

			response.put("code", 200);

			response.put("data", users);
		}
		catch(Exception e)
		{
			response.put("code", 500);

			response.put(
					"message",
					e.getMessage()
			);
		}

		return response;
	}

	public Object logout(String token)
	{
		Map<String, Object> response = new HashMap<>();

		try
		{
			Users U = UR.findByToken(token);

			if (U != null)
			{
				U.setToken(null);
				UR.save(U);
			}

			response.put("code", 200);
			response.put("message", "Logged out successfully.");
		}
		catch(Exception e)
		{
			response.put("code", 500);
			response.put("message", e.getMessage());
		}

		return response;
	}

	// ================= UPDATE USER STATUS =================

	public Object updateUserStatus(Map<String, Object> data)
	{
		Map<String, Object> response =
				new HashMap<>();

		try
		{
			Long id =
					Long.valueOf(
						data.get("id")
							.toString()
					);

			int status =
					Integer.valueOf(
						data.get("status")
							.toString()
					);

			Users U =
					UR.findById(id)
						.orElse(null);

			if(U == null)
			{
				response.put("code", 404);

				response.put(
					"message",
					"User not found"
				);

				return response;
			}

			U.setStatus(status);

			UR.save(U);

			response.put("code", 200);

			response.put(
				"message",
				"User status has been updated."
			);
		}
		catch(Exception e)
		{
			response.put("code", 500);

			response.put(
				"message",
				e.getMessage()
			);
		}

		return response;
	}
}
