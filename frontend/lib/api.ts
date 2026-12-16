export const API_BASE = process.env.NEXT_PUBLIC_API_BASE || "http://localhost:8080/api/v1";

export interface MembershipSummary {
  organizationId: string;
  organizationCode: string;
  organizationName: string;
  ecosystem: string;
  roles: string[];
}

export interface AuthSession {
  accessToken: string;
  userId: string;
  email: string;
  fullName: string;
  activeOrganizationId: string | null;
  activeRoles: string[];
  platformAdmin: boolean;
  memberships: MembershipSummary[];
}

export async function apiFetch<T>(
  path: string,
  options: RequestInit = {},
  token?: string | null,
  activeOrgId?: string | null
): Promise<T> {
  const headers: Record<string, string> = {
    "Content-Type": "application/json",
    ...(options.headers as Record<string, string> | undefined),
  };
  if (token) {
    headers["Authorization"] = `Bearer ${token}`;
  }
  if (activeOrgId) {
    headers["X-Organization-Id"] = activeOrgId;
  }

  const res = await fetch(`${API_BASE}${path}`, { ...options, headers });
  if (!res.ok) {
    let msg = `HTTP ${res.status}`;
    try {
      const errBody = await res.json();
      msg = errBody.message || errBody.error || msg;
    } catch {
      // ignore non-json
    }
    throw new Error(msg);
  }
  return res.json();
}
