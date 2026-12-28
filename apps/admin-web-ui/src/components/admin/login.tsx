"use client";

import { Alert, Button, Card, Form, Input, Typography } from "antd";
import { useState } from "react";
import { loginAdmin } from "../../lib/admin-api";
import { useAdminAuth } from "./auth-provider";

export function Login() {
  const { login } = useAdminAuth();
  const [email, setEmail] = useState("chi.admin@resort.demo");
  const [password, setPassword] = useState("DemoPass123!");
  const [error, setError] = useState<string>();
  const submit = async () => {
    try {
      setError(undefined);
      login(await loginAdmin(email, password));
    } catch (reason) {
      setError(
        reason instanceof Error ? reason.message : "Không đăng nhập được.",
      );
    }
  };
  return (
    <div className="login-page">
      <Card className="login-card">
        <Typography.Text type="secondary">RESORT MANAGEMENT</Typography.Text>
        <Typography.Title level={2}>Đăng nhập quản trị</Typography.Title>
        <Typography.Paragraph type="secondary">
          Quản lý phòng, dịch vụ và nhân viên. Tải lại trang cần đăng nhập lại.
        </Typography.Paragraph>
        {error && (
          <Alert
            type="error"
            showIcon
            message={error}
            style={{ marginBottom: 16 }}
          />
        )}
        <Form layout="vertical" onFinish={submit}>
          <Form.Item label="Email">
            <Input
              value={email}
              onChange={(event) => setEmail(event.target.value)}
            />
          </Form.Item>
          <Form.Item label="Mật khẩu">
            <Input.Password
              value={password}
              onChange={(event) => setPassword(event.target.value)}
            />
          </Form.Item>
          <Button type="primary" htmlType="submit" block>
            Vào trang quản trị
          </Button>
        </Form>
        <Typography.Paragraph type="secondary" className="demo-credential">
          Mẫu: chi.admin@resort.demo / DemoPass123!
        </Typography.Paragraph>
      </Card>
    </div>
  );
}
