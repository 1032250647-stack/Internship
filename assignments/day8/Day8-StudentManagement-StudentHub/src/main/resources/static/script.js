const api = '';
let allCourses = [];

async function json(url, opt) {
  const r = await fetch(api + url, opt);
  if (!r.ok) {
    let msg = r.statusText;
    try {
      const err = await r.json();
      msg = err.error || err.message || msg;
    } catch (_) {}
    throw Error(msg);
  }
  if (r.status === 204) return null;
  return r.json();
}

function esc(v) {
  return String(v ?? '').replace(/[&<>"']/g, ch => ({
    '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;'
  }[ch]));
}

function setMsg(text, isError = false) {
  const el = document.querySelector('#form-msg');
  el.textContent = text;
  el.className = isError ? 'msg err' : 'msg ok';
}

async function addStudent(e) {
  e.preventDefault();
  const name = document.querySelector('#name').value.trim();
  const cgpa = parseFloat(document.querySelector('#cgpa').value);
  const departmentId = Number(document.querySelector('#newDept').value);
  const courseId = document.querySelector('#newCourse').value;

  if (!name || Number.isNaN(cgpa) || !departmentId) {
    setMsg('Please fill in name, valid CGPA (0-10), and department.', true);
    return;
  }

  try {
    const created = await json('/students', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ name, cgpa, departmentId })
    });
    if (courseId) {
      await json(`/students/${created.id}/courses/${courseId}`, { method: 'POST' });
    }
    document.querySelector('#add-form').reset();
    setMsg(`Added student "${created.name}" (ID ${created.id}).`);
    await load();
  } catch (err) {
    setMsg(err.message, true);
  }
}

async function enrollStudent(studentId) {
  const select = document.querySelector(`#enroll-${studentId}`);
  const courseId = select ? select.value : '';
  if (!courseId) return;
  try {
    await json(`/students/${studentId}/courses/${courseId}`, { method: 'POST' });
    setMsg(`Enrolled student #${studentId}.`);
    await load();
  } catch (err) {
    setMsg(err.message, true);
  }
}

async function deleteStudent(studentId) {
  try {
    await json(`/students/${studentId}`, { method: 'DELETE' });
    setMsg(`Deleted student #${studentId}.`);
    await load();
  } catch (err) {
    setMsg(err.message, true);
  }
}

async function load() {
  try {
    const q = new URLSearchParams({
      search: document.querySelector('#search').value,
      dept: document.querySelector('#dept').value,
      page: 0,
      size: 10,
      sort: 'id',
      direction: 'asc'
    });
    const p = await json('/students?' + q);
    document.querySelector('#students').textContent = p.totalElements;
    const courseOpts = allCourses.map(c => `<option value="${c.id}">${esc(c.title)}</option>`).join('');
    document.querySelector('#rows').innerHTML = p.content.map(s => `
      <tr>
        <td>${s.id}</td>
        <td>${esc(s.name)}</td>
        <td>${esc(s.department)}</td>
        <td>${s.cgpa}</td>
        <td>${[...s.courses].map(esc).join(', ') || '—'}</td>
        <td class="actions">
          <select id="enroll-${s.id}">
            <option value="">Enroll…</option>
            ${courseOpts}
          </select>
          <button type="button" onclick="enrollStudent(${s.id})">Enroll</button>
          <button type="button" class="danger" onclick="deleteStudent(${s.id})">Delete</button>
        </td>
      </tr>
    `).join('');
    document.querySelector('#page').textContent = `Page ${p.number + 1} of ${Math.max(p.totalPages, 1)}`;
  } catch (e) {
    document.querySelector('#status').textContent = e.message;
  }
}

async function start() {
  try {
    await json('/health');
    document.querySelector('#status').textContent = 'API connected';
    const [d, c] = await Promise.all([json('/departments'), json('/courses')]);
    allCourses = c;
    document.querySelector('#departments').textContent = d.length;
    document.querySelector('#courses').textContent = c.length;
    const deptOpts = d.map(x => `<option value="${x.id}">${esc(x.name)}</option>`).join('');
    document.querySelector('#dept').innerHTML = '<option value="">All departments</option>' + deptOpts;
    document.querySelector('#newDept').innerHTML = '<option value="">Select department</option>' + deptOpts;
    document.querySelector('#newCourse').innerHTML = '<option value="">Course (optional)</option>' +
      c.map(x => `<option value="${x.id}">${esc(x.title)}</option>`).join('');
    await load();
  } catch (e) {
    document.querySelector('#status').textContent = 'API unavailable';
  }
}

start();
