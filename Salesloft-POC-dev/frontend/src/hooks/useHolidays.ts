import { useState, useEffect, useCallback } from 'react';
import { listHolidays } from '../api/holidayApi';
import type { HolidayResponse, HolidayFilters } from '../types/holiday.types';

interface UseHolidaysResult {
  holidays: HolidayResponse[];
  total: number;
  page: number;
  pageSize: number;
  loading: boolean;
  error: string | null;
  filters: HolidayFilters;
  setFilters: (filters: HolidayFilters) => void;
  setPage: (page: number) => void;
  setPageSize: (pageSize: number) => void;
  refetch: () => void;
}

export function useHolidays(initialFilters: HolidayFilters = {}): UseHolidaysResult {
  const [holidays, setHolidays] = useState<HolidayResponse[]>([]);
  const [total, setTotal] = useState(0);
  const [page, setPage] = useState(0);
  const [pageSize, setPageSize] = useState(20);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [filters, setFilters] = useState<HolidayFilters>(initialFilters);

  const fetchHolidays = useCallback(async () => {
    setLoading(true);
    setError(null);
    try {
      const response = await listHolidays(filters, page, pageSize);
      setHolidays(response.holidays);
      setTotal(response.total);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to fetch holidays');
      setHolidays([]);
      setTotal(0);
    } finally {
      setLoading(false);
    }
  }, [filters, page, pageSize]);

  useEffect(() => {
    fetchHolidays();
  }, [fetchHolidays]);

  return {
    holidays,
    total,
    page,
    pageSize,
    loading,
    error,
    filters,
    setFilters,
    setPage,
    setPageSize,
    refetch: fetchHolidays,
  };
}