import { fireEvent, render, screen, within } from '@testing-library/react';
import { describe, expect, it, vi } from 'vitest';
import HolidayTable from '../components/HolidayTable';
import type { HolidayResponse } from '../types/holiday.types';

const holidays: HolidayResponse[] = [
  {
    id: 1, name: 'Winter break', date: '2026-01-01', effective_from: '2026-01-01',
    region: 'North', facility_id: 1, is_currently_effective: false, created_at: '2026-01-01', created_by: 'test',
  },
  {
    id: 2, name: 'Spring break', date: '2026-03-01', effective_from: '2026-03-01',
    region: 'North', facility_id: 1, is_currently_effective: true, created_at: '2026-01-01', created_by: 'test',
  },
  {
    id: 3, name: 'Summer closure', date: '2026-07-01', effective_from: '2026-07-01',
    region: 'North', facility_id: 1, is_currently_effective: true, created_at: '2026-01-01', created_by: 'test',
  },
];

function visibleNames() {
  const table = screen.getByRole('table', { name: 'Holiday entries table' });
  return within(table).getAllByRole('row').slice(1).map((row) => within(row).getAllByRole('cell')[0].textContent);
}

describe('HolidayTable search', () => {
  it('matches names case-insensitively and combines with the active filter', () => {
    render(<HolidayTable holidays={holidays} loading={false} onEdit={vi.fn()} onDelete={vi.fn()} />);
    const search = screen.getByRole<HTMLInputElement>('searchbox', { name: 'Search holidays' });
    fireEvent.change(search, { target: { value: 'BREAK' } });
    expect(visibleNames()).toEqual(['Winter break', 'Spring break']);
    fireEvent.click(screen.getByRole('checkbox', { name: 'Show active holidays only' }));
    expect(visibleNames()).toEqual(['Spring break']);
  });

  it('clears the search and keeps controls available for an empty result', () => {
    render(<HolidayTable holidays={holidays} loading={false} onEdit={vi.fn()} onDelete={vi.fn()} />);
    const search = screen.getByRole<HTMLInputElement>('searchbox', { name: 'Search holidays' });
    fireEvent.change(search, { target: { value: 'does not exist' } });
    expect(screen.getByRole('status').textContent).toBe('No holidays match your search.');
    expect(screen.getByRole('checkbox', { name: 'Show active holidays only' })).toBeTruthy();
    fireEvent.change(search, { target: { value: '' } });
    expect(visibleNames()).toEqual(['Winter break', 'Spring break', 'Summer closure']);
  });
});
