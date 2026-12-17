export interface Credentials {
  username: string;
  password: string;
}

export interface UserResponse {
  id: string;
  username: string;
  displayName: string;
  avatarId: string | null;
  bio: string;
  createdAt: number;
}

export interface AuthResponse {
  token: string;
  user: UserResponse;
}
