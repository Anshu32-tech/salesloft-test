import { fireEvent, render, screen, within } from '@testing-library/react';
import { describe, expect, it, vi } from 'vitest';
import HolidayTable from '../components/HolidayTable';
import type { HolidayResponse } from '../types/holiday.types';

const inactive: HolidayResponse = {
  id: 1,
  name: 'Winter break',
  date: '2026-01-01',
  effective_from: '2026-01-01',
  region: 'North',
  facility_id: 1,
  is_currently_effective: false,
  created_at: '2026-01-01',
  created_by: 'test',
};
const active: HolidayResponse = { ...inactive, id: 2, name: 'Spring break', is_currently_effective: true };

function visibleNames() {
  const table = screen.getByRole('table', { name: 'Holiday entries table' });
  return within(table).getAllByRole('row').slice(1).map((row) => within(row).getAllByRole('cell')[0].textContent);
}

describe('HolidayTable active filter', () => {
  it('shows all rows initially, filters out inactive holidays, and restores the original order', () => {
    render(<HolidayTable holidays={[inactive, active]} loading={false} onEdit={vi.fn()} onDelete={vi.fn()} />);
    const filter = screen.getByRole<HTMLInputElement>('checkbox', { name: 'Show active holidays only' });

    expect(filter.checked).toBe(false);
    expect(visibleNames()).toEqual(['Winter break', 'Spring break']);
    fireEvent.click(filter);
    expect(visibleNames()).toEqual(['Spring break']);
    fireEvent.click(filter);
    expect(visibleNames()).toEqual(['Winter break', 'Spring break']);
  });

  it('keeps the filter available when none of the loaded holidays are active', () => {
    render(<HolidayTable holidays={[inactive]} loading={false} onEdit={vi.fn()} onDelete={vi.fn()} />);
    const filter = screen.getByRole('checkbox', { name: 'Show active holidays only' });

    fireEvent.click(filter);
    expect(screen.getByRole('status').textContent).toBe('No active holidays found.');
    expect(screen.queryByRole('table')).toBeNull();
    fireEvent.click(filter);
    expect(visibleNames()).toEqual(['Winter break']);
  });
});
