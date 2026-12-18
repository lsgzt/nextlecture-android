import test from 'node:test';
import assert from 'node:assert/strict';
import {
  authorizedScopeValue,
  isLeaderboardEligible,
  leaderboardQuery,
  rankLeaderboard,
  summarizeLeaderboardRecords,
} from './leaderboard.js';

const marked = (date, status, updatedAt = `${date}T10:00:00.000Z`) => ({
  attendance_date: date,
  status,
  created_at: updatedAt,
  updated_at: updatedAt,
});

test('leaderboard query defaults to subsection scope', () => {
  assert.deepEqual(leaderboardQuery({}), { scope: 'subsection', value: '' });
  assert.deepEqual(leaderboardQuery({ scope: 'all' }), { scope: 'all', value: '' });
});

test('leaderboard query rejects unknown scopes', () => {
  assert.throws(() => leaderboardQuery({ scope: 'student' }));
  assert.throws(() => leaderboardQuery({ scope: 'branch', unexpected: 'value' }));
});

test('non-all scope values cannot scrape another group', () => {
  const student = { subsection: 'ITB2', section: 'IT', branch: 'Information Technology' };
  assert.equal(authorizedScopeValue(student, { scope: 'subsection', value: 'ITB1' }), 'ITB2');
  assert.equal(authorizedScopeValue(student, { scope: 'section', value: 'CSE' }), 'IT');
  assert.equal(authorizedScopeValue(student, { scope: 'branch', value: 'CSE' }), 'Information Technology');
  assert.equal(authorizedScopeValue(student, { scope: 'all', value: 'secret' }), '');
});

test('only same-day self-reported records are eligible for eligibility checks', () => {
  assert.equal(isLeaderboardEligible(marked('2026-08-27', 'present'), '2026-08-27'), true);
  assert.equal(isLeaderboardEligible(marked('2026-08-26', 'present', '2026-08-27T10:00:00.000Z'), '2026-08-27'), false);
  assert.equal(isLeaderboardEligible(marked('2026-08-28', 'present', '2026-08-28T10:00:00.000Z'), '2026-08-27'), false);
  assert.equal(isLeaderboardEligible(marked('2026-08-27', 'present', '2026-08-26T17:00:00.000Z'), '2026-08-27'), false);
});

test('streak counts consecutive all-present marked days and skips unmarked weekends', () => {
  const records = [
    marked('2026-08-24', 'present'),
    marked('2026-08-25', 'present'),
    marked('2026-08-26', 'present'),
    marked('2026-08-27', 'present'),
  ];
  assert.equal(summarizeLeaderboardRecords(records, '2026-08-30').currentStreak, 4);
  assert.equal(summarizeLeaderboardRecords([...records, marked('2026-08-26', 'absent')], '2026-08-27').currentStreak, 1);
  assert.equal(summarizeLeaderboardRecords([marked('2026-08-26', 'present')], '2026-08-27').currentStreak, 1);
});

test('board totals match the personal record including historically corrected marks', () => {
  // The old same-day eligibility cut made board totals differ from the
  // student's own Attendance screen; totals now come from every stored record.
  const records = [
    marked('2026-08-26', 'present', '2026-08-27T10:00:00.000Z'), // corrected later
    marked('2026-08-27', 'present'),
  ];
  const summary = summarizeLeaderboardRecords(records, '2026-08-27');
  assert.equal(summary.markedTotal, 2);
  assert.equal(summary.present, 2);
});

test('ranking sorts by marked count first, so a rarely-marking student cannot top the board', () => {
  const rows = rankLeaderboard([
    { studentId: 'c', displayName: 'Zara', stats: { percentage: 100, currentStreak: 1, markedTotal: 2, present: 2, absent: 0, lastMarkedAt: null } },
    { studentId: 'a', displayName: 'Aman', stats: { percentage: 95, currentStreak: 3, markedTotal: 60, present: 57, absent: 3, lastMarkedAt: null } },
    { studentId: 'b', displayName: 'Bhavya', stats: { percentage: 80, currentStreak: 9, markedTotal: 90, present: 72, absent: 18, lastMarkedAt: null } },
    { studentId: 'd', displayName: 'No marks', stats: { percentage: null, currentStreak: 0, markedTotal: 0, present: 0, absent: 0, lastMarkedAt: null } },
    { studentId: 'e', displayName: 'Tiny streak', stats: { percentage: 100, currentStreak: 8, markedTotal: 8, present: 8, absent: 0, lastMarkedAt: null } },
    { studentId: 'f', displayName: 'Below minimum', stats: { percentage: 100, currentStreak: 2, markedTotal: 4, present: 4, absent: 0, lastMarkedAt: null } },
  ]);
  // Bhavya (90 marked) beats Aman (60) despite the lower percentage: activity
  // outranks a perfect-but-tiny record, which is exactly the "no student who
  // rarely marks sits on top" requirement.
  assert.deepEqual(rows.map((row) => [row.rank, row.name]), [[1, 'Bhavya'], [2, 'Aman']]);
  assert.equal(rows[0].studentId, 'b');
});

test('students below the minimum marked-lecture threshold do not rank', () => {
  const rows = rankLeaderboard([
    { studentId: 'a', displayName: 'Aman', stats: { percentage: 100, currentStreak: 3, markedTotal: 15, present: 15, absent: 0, lastMarkedAt: null } },
    { studentId: 'f', displayName: 'Few', stats: { percentage: 100, currentStreak: 2, markedTotal: 4, present: 4, absent: 0, lastMarkedAt: null } },
  ]);
  assert.deepEqual(rows.map((row) => row.name), ['Aman']);
});
