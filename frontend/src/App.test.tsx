import { render, screen } from '@testing-library/react';
import { describe, expect, it } from 'vitest';
import App from './App';

describe('App', () => {
  it('renders UTE NCKH title', () => {
    render(<App />);
    expect(screen.getByText(/Hệ thống Quản lý Đề tài/i)).toBeInTheDocument();
  });
});
