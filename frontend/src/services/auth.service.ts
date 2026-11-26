import api from "./api";
import type {
  AuthResponse,
  LoginPayload,
  RegisterPayload,
  ApiResponse,
} from "../types/auth.types";

export const authService = {
  async login(payload: LoginPayload): Promise<AuthResponse> {
    const { data } = await api.post<ApiResponse<AuthResponse>>(
      "/auth/login",
      payload,
    );
    return data.data;
  },
  async register(payload: RegisterPayload): Promise<AuthResponse> {
    const { data } = await api.post<ApiResponse<AuthResponse>>(
      "/auth/register",
      payload,
    );
    return data.data;
  },
};
