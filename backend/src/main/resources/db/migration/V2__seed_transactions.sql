-- Demo transactions spread across the last 6 months (relative to the migration run date),
-- so balance, savings rate, by-category and monthly charts all look realistic.
-- Date helper:  month start N months ago, offset by (day-1) days.

insert into transactions (description, amount, type, category, account, tx_date, note, version, created_at, updated_at) values
  -- recurring monthly salary (INCOME)
  ('Monthly salary', 3200.00, 'INCOME', 'SALARY', 'CHECKING', (date_trunc('month', current_date) - interval '5 months')::date, 'Employer payroll', 0, now(), now()),
  ('Monthly salary', 3200.00, 'INCOME', 'SALARY', 'CHECKING', (date_trunc('month', current_date) - interval '4 months')::date, 'Employer payroll', 0, now(), now()),
  ('Monthly salary', 3200.00, 'INCOME', 'SALARY', 'CHECKING', (date_trunc('month', current_date) - interval '3 months')::date, 'Employer payroll', 0, now(), now()),
  ('Monthly salary', 3200.00, 'INCOME', 'SALARY', 'CHECKING', (date_trunc('month', current_date) - interval '2 months')::date, 'Employer payroll', 0, now(), now()),
  ('Monthly salary', 3200.00, 'INCOME', 'SALARY', 'CHECKING', (date_trunc('month', current_date) - interval '1 months')::date, 'Employer payroll', 0, now(), now()),
  ('Monthly salary', 3200.00, 'INCOME', 'SALARY', 'CHECKING', (date_trunc('month', current_date))::date, 'Employer payroll', 0, now(), now()),

  -- extra income
  ('Freelance project', 640.00, 'INCOME', 'OTHER', 'CHECKING', (date_trunc('month', current_date) - interval '4 months' + interval '17 days')::date, 'Side gig', 0, now(), now()),
  ('Tax refund', 210.50, 'INCOME', 'OTHER', 'SAVINGS', (date_trunc('month', current_date) - interval '2 months' + interval '8 days')::date, 'Annual refund', 0, now(), now()),

  -- month 5 ago
  ('Rent', 1150.00, 'EXPENSE', 'HOUSING', 'CHECKING', (date_trunc('month', current_date) - interval '5 months' + interval '2 days')::date, 'Apartment', 0, now(), now()),
  ('Supermarket', 86.40, 'EXPENSE', 'FOOD', 'CARD', (date_trunc('month', current_date) - interval '5 months' + interval '5 days')::date, 'Weekly groceries', 0, now(), now()),
  ('Metro pass', 59.00, 'EXPENSE', 'TRANSPORT', 'CARD', (date_trunc('month', current_date) - interval '5 months' + interval '6 days')::date, 'Monthly pass', 0, now(), now()),
  ('Electricity bill', 72.30, 'EXPENSE', 'UTILITIES', 'CHECKING', (date_trunc('month', current_date) - interval '5 months' + interval '11 days')::date, null, 0, now(), now()),
  ('Cinema night', 24.00, 'EXPENSE', 'ENTERTAINMENT', 'CASH', (date_trunc('month', current_date) - interval '5 months' + interval '19 days')::date, 'Weekend', 0, now(), now()),

  -- month 4 ago
  ('Rent', 1150.00, 'EXPENSE', 'HOUSING', 'CHECKING', (date_trunc('month', current_date) - interval '4 months' + interval '2 days')::date, 'Apartment', 0, now(), now()),
  ('Pharmacy', 31.90, 'EXPENSE', 'HEALTH', 'CARD', (date_trunc('month', current_date) - interval '4 months' + interval '7 days')::date, 'Prescription', 0, now(), now()),
  ('Clothing store', 129.99, 'EXPENSE', 'SHOPPING', 'CARD', (date_trunc('month', current_date) - interval '4 months' + interval '10 days')::date, 'New jacket', 0, now(), now()),
  ('Groceries', 64.10, 'EXPENSE', 'FOOD', 'CARD', (date_trunc('month', current_date) - interval '4 months' + interval '14 days')::date, 'Midweek shop', 0, now(), now()),
  ('Fuel', 58.75, 'EXPENSE', 'TRANSPORT', 'CARD', (date_trunc('month', current_date) - interval '4 months' + interval '21 days')::date, 'Fill-up', 0, now(), now()),

  -- month 3 ago
  ('Rent', 1150.00, 'EXPENSE', 'HOUSING', 'CHECKING', (date_trunc('month', current_date) - interval '3 months' + interval '2 days')::date, 'Apartment', 0, now(), now()),
  ('Internet bill', 39.99, 'EXPENSE', 'UTILITIES', 'CHECKING', (date_trunc('month', current_date) - interval '3 months' + interval '9 days')::date, 'Fibre', 0, now(), now()),
  ('Restaurant dinner', 52.80, 'EXPENSE', 'FOOD', 'CARD', (date_trunc('month', current_date) - interval '3 months' + interval '13 days')::date, 'Birthday', 0, now(), now()),
  ('Streaming subscription', 15.99, 'EXPENSE', 'ENTERTAINMENT', 'CARD', (date_trunc('month', current_date) - interval '3 months' + interval '16 days')::date, 'Monthly', 0, now(), now()),
  ('Gym membership', 29.00, 'EXPENSE', 'HEALTH', 'CHECKING', (date_trunc('month', current_date) - interval '3 months' + interval '24 days')::date, null, 0, now(), now()),

  -- month 2 ago
  ('Rent', 1150.00, 'EXPENSE', 'HOUSING', 'CHECKING', (date_trunc('month', current_date) - interval '2 months' + interval '2 days')::date, 'Apartment', 0, now(), now()),
  ('Supermarket', 91.20, 'EXPENSE', 'FOOD', 'CARD', (date_trunc('month', current_date) - interval '2 months' + interval '5 days')::date, 'Weekly groceries', 0, now(), now()),
  ('Taxi', 18.50, 'EXPENSE', 'TRANSPORT', 'CASH', (date_trunc('month', current_date) - interval '2 months' + interval '12 days')::date, 'Late night', 0, now(), now()),
  ('Electronics', 199.00, 'EXPENSE', 'SHOPPING', 'CARD', (date_trunc('month', current_date) - interval '2 months' + interval '18 days')::date, 'Headphones', 0, now(), now()),
  ('Water bill', 28.40, 'EXPENSE', 'UTILITIES', 'CHECKING', (date_trunc('month', current_date) - interval '2 months' + interval '23 days')::date, null, 0, now(), now()),

  -- month 1 ago
  ('Rent', 1150.00, 'EXPENSE', 'HOUSING', 'CHECKING', (date_trunc('month', current_date) - interval '1 months' + interval '2 days')::date, 'Apartment', 0, now(), now()),
  ('Groceries', 77.65, 'EXPENSE', 'FOOD', 'CARD', (date_trunc('month', current_date) - interval '1 months' + interval '8 days')::date, 'Weekly shop', 0, now(), now()),
  ('Concert tickets', 89.00, 'EXPENSE', 'ENTERTAINMENT', 'CARD', (date_trunc('month', current_date) - interval '1 months' + interval '15 days')::date, 'Live show', 0, now(), now()),
  ('Dentist', 120.00, 'EXPENSE', 'HEALTH', 'CHECKING', (date_trunc('month', current_date) - interval '1 months' + interval '20 days')::date, 'Check-up', 0, now(), now()),
  ('Bus ticket', 12.00, 'EXPENSE', 'TRANSPORT', 'CASH', (date_trunc('month', current_date) - interval '1 months' + interval '26 days')::date, null, 0, now(), now()),

  -- current month
  ('Rent', 1150.00, 'EXPENSE', 'HOUSING', 'CHECKING', (date_trunc('month', current_date) + interval '2 days')::date, 'Apartment', 0, now(), now()),
  ('Supermarket', 83.10, 'EXPENSE', 'FOOD', 'CARD', (date_trunc('month', current_date) + interval '4 days')::date, 'Weekly groceries', 0, now(), now()),
  ('Phone bill', 22.00, 'EXPENSE', 'UTILITIES', 'CHECKING', (date_trunc('month', current_date) + interval '7 days')::date, 'Mobile plan', 0, now(), now()),
  ('Coffee shop', 9.60, 'EXPENSE', 'FOOD', 'CASH', (date_trunc('month', current_date) + interval '9 days')::date, 'Flat white', 0, now(), now()),
  ('Online course', 49.00, 'EXPENSE', 'OTHER', 'CARD', (date_trunc('month', current_date) + interval '11 days')::date, 'Self-study', 0, now(), now());
