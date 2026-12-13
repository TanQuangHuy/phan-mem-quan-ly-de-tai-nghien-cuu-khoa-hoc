import { render, screen } from '@testing-library/react';
import { describe, expect, it } from 'vitest';
import App from './App';

describe('App', () => {
  it('renders the Vietnamese sign-in form', () => {
    render(<App />);
    expect(screen.getByRole('heading', { name: /Chào mừng trở lại/i })).toBeInTheDocument();
    expect(screen.getByPlaceholderText(/Nhập tên đăng nhập/i)).toBeInTheDocument();
    expect(screen.getByPlaceholderText(/Nhập mật khẩu/i)).toBeInTheDocument();
  });
});
