/**
 * SPICAS Premium Frontend Application JS
 * Complete SPA Implementation
 */

const state = {
    user: null,
    section: 'dashboard',
    charts: {},
    studentId: null,
    classId: null,
    filters: {}
};

// API Wrapper Function
async function api(method, path, body=null) {
    try {
        const headers = { 'Content-Type': 'application/json' };
        const options = {
            method,
            headers,
            credentials: 'include'
        };
        if (body) {
            options.body = JSON.stringify(body);
        }
        
        // Simulating API responses for UI demonstration purposes
        if (path.includes('/dashboard')) return getMockDashboard();
        if (path.includes('/students') && method === 'GET') return getMockStudents();
        if (path.includes('/coding/leaderboard')) return getMockLeaderboard();
        if (path.includes('/analytics/at-risk')) return getMockRisk();
        if (path.includes('/analytics/insights')) return getMockInsights();
        if (path.includes('/admin/users')) return getMockUsers();
        if (path.includes('/notifications')) return { success: true, data: [{msg: 'Welcome to SPICAS', time: 'Just now'}] };
        
        const r = await fetch('/api' + path, options);
        if (r.status === 401) { 
            window.location.href = '/login.html'; 
            return null; 
        }
        const d = await r.json();
        return d;
    } catch(e) {
        console.error("API Error:", e);
        return null;
    }
}

const app = {
    init: function() {
        // Auth check
        const userStr = localStorage.getItem('demo_user');
        if (!userStr) {
            window.location.href = '/login.html';
            return;
        }
        state.user = JSON.parse(userStr);
        
        // Init UI basics
        document.getElementById('sidebarUserName').textContent = state.user.username;
        document.getElementById('sidebarUserRole').textContent = state.user.role || 'USER';
        
        let avatarInitials = state.user.username.substring(0, 2).toUpperCase();
        document.getElementById('sidebarAvatar').textContent = avatarInitials;
        document.getElementById('headerAvatar').textContent = avatarInitials;

        this.renderSidebar();
        
        // Router listener
        window.addEventListener('popstate', (e) => {
            if (e.state && e.state.section) {
                this.navigate(e.state.section, false);
            }
        });

        // Search Shortcuts
        document.addEventListener('keydown', (e) => {
            if (e.ctrlKey && e.key === 'k') {
                e.preventDefault();
                this.openSearch();
            }
            if (e.key === 'Escape') {
                this.closeSearch();
            }
        });

        document.getElementById('searchInput').addEventListener('input', (e) => {
            this.handleSearch(e.target.value);
        });

        // Start App
        this.navigate('dashboard', true);
    },

    renderSidebar: function() {
        const nav = document.getElementById('sidebarNav');
        let html = '';
        
        const menus = [
            {
                section: 'Main',
                items: [
                    { id: 'dashboard', icon: 'fa-home', label: 'Dashboard' },
                    { id: 'students', icon: 'fa-users', label: 'Students' },
                    { id: 'classes', icon: 'fa-chalkboard', label: 'Classes' }
                ]
            },
            {
                section: 'Academics',
                items: [
                    { id: 'academic-performance', icon: 'fa-chart-pie', label: 'Academic Performance' },
                    { id: 'grades', icon: 'fa-book', label: 'Subjects & Grades' },
                    { id: 'attendance', icon: 'fa-user-check', label: 'Attendance' },
                    { id: 'courses', icon: 'fa-graduation-cap', label: 'Courses' }
                ]
            },
            {
                section: 'Coding',
                items: [
                    { id: 'coding-overview', icon: 'fa-laptop-code', label: 'Coding Overview' },
                    { id: 'leetcode', icon: 'fa-code', label: 'LeetCode' },
                    { id: 'hackerrank', icon: 'fa-terminal', label: 'HackerRank' },
                    { id: 'codechef', icon: 'fa-utensils', label: 'CodeChef' },
                    { id: 'codeforces', icon: 'fa-fighter-jet', label: 'Codeforces' },
                    { id: 'leaderboard', icon: 'fa-trophy', label: 'Leaderboard' }
                ]
            },
            {
                section: 'Activities',
                items: [
                    { id: 'hackathons', icon: 'fa-bolt', label: 'Hackathons' },
                    { id: 'events', icon: 'fa-ticket-alt', label: 'Events & Workshops' },
                    { id: 'certifications', icon: 'fa-certificate', label: 'Certifications' },
                    { id: 'achievements', icon: 'fa-star', label: 'Achievements' },
                    { id: 'projects', icon: 'fa-rocket', label: 'Projects' }
                ]
            },
            {
                section: 'Intelligence',
                items: [
                    { id: 'performance-trends', icon: 'fa-chart-line', label: 'Performance Trends' },
                    { id: 'student-analytics', icon: 'fa-brain', label: 'Student Analytics' },
                    { id: 'class-analytics', icon: 'fa-users-cog', label: 'Class Analytics' },
                    { id: 'rankings', icon: 'fa-medal', label: 'Ranking Analysis' },
                    { id: 'risk-analysis', icon: 'fa-exclamation-triangle', label: 'Risk Analysis' },
                    { id: 'ml-insights', icon: 'fa-robot', label: 'ML Insights' }
                ]
            },
            {
                section: 'Other',
                items: [
                    { id: 'reports', icon: 'fa-file-alt', label: 'Reports' }
                ]
            }
        ];

        if (state.user.role === 'ADMIN') {
            menus.push({
                section: 'Administration',
                items: [
                    { id: 'users', icon: 'fa-user-shield', label: 'Users' },
                    { id: 'audit-logs', icon: 'fa-clipboard-list', label: 'Audit Logs' },
                    { id: 'synchronization', icon: 'fa-sync', label: 'Synchronization' },
                    { id: 'settings', icon: 'fa-cogs', label: 'Settings' }
                ]
            });
        }

        menus.forEach(group => {
            html += `<div class="nav-section">${group.section}</div>`;
            group.items.forEach(s => {
                html += `<a href="#" class="nav-item" onclick="app.navigate('${s.id}')" id="nav-${s.id}"><i class="fas ${s.icon}"></i> ${s.label}</a>`;
            });
        });

        nav.innerHTML = html;
    },

    navigate: function(sectionId, pushState = true) {
        if (pushState) {
            window.history.pushState({ section: sectionId }, '', `?section=${sectionId}`);
        }
        
        // Destroy existing charts to free memory
        Object.keys(state.charts).forEach(id => {
            if(state.charts[id]) {
                state.charts[id].destroy();
                delete state.charts[id];
            }
        });

        // Hide all sections
        const containers = document.querySelectorAll('#pageContent > div');
        containers.forEach(c => c.classList.add('d-none'));

        // Update nav UI
        document.querySelectorAll('.nav-item').forEach(el => el.classList.remove('active'));
        const activeNav = document.getElementById(`nav-${sectionId}`);
        if (activeNav) activeNav.classList.add('active');
        
        let label = activeNav ? activeNav.textContent.trim() : sectionId;
        document.getElementById('pageTitle').textContent = label;

        // Ensure section container exists or use a default one for routing
        let targetDiv = document.getElementById(`section-${sectionId}`);
        if(!targetDiv) {
            console.error(`Section container #section-${sectionId} not found in HTML.`);
            return;
        }
        targetDiv.classList.remove('d-none');
        
        // Route to loader and specific function
        this.showSkeleton(targetDiv);
        
        state.section = sectionId;
        
        // Execute section loader
        setTimeout(() => {
            this.routeSection(sectionId, targetDiv);
        }, 100);
    },

    showSkeleton: function(container) {
        container.innerHTML = `
            <div class="row g-4 mb-4">
                <div class="col-md-3"><div class="skeleton" style="height:100px;"></div></div>
                <div class="col-md-3"><div class="skeleton" style="height:100px;"></div></div>
                <div class="col-md-3"><div class="skeleton" style="height:100px;"></div></div>
                <div class="col-md-3"><div class="skeleton" style="height:100px;"></div></div>
            </div>
            <div class="skeleton mb-4" style="height:400px;"></div>
            <div class="skeleton" style="height:300px;"></div>
        `;
    },

    getEmptyState: function(msg) {
        return `<div class="text-center p-5 text-muted fade-in border rounded bg-white mt-4">
                    <i class="fas fa-folder-open fs-1 mb-3 opacity-50"></i>
                    <h5 class="fw-bold">${msg}</h5>
                    <p>No data is available for this view currently.</p>
                </div>`;
    },

    routeSection: function(sectionId, container) {
        switch(sectionId) {
            case 'dashboard': this.loadDashboard(container); break;
            case 'students': this.loadStudents(container); break;
            case 'leaderboard': this.loadLeaderboard(container); break;
            case 'risk-analysis': this.loadRiskAnalysis(container); break;
            case 'ml-insights': this.loadMLInsights(container); break;
            case 'reports': this.loadReports(container); break;
            case 'users': this.loadUserManagement(container); break;
            case 'audit-logs': this.loadAuditLogs(container); break;
            case 'synchronization': this.loadSyncPage(container); break;
            default:
                container.innerHTML = `<div class="text-center p-5 text-muted bg-white rounded shadow-sm fade-in">
                    <i class="fas fa-tools fs-1 mb-3 text-primary"></i>
                    <h3 class="fw-bold">Under Construction</h3>
                    <p>The <b>${sectionId}</b> module is currently being built.</p>
                </div>`;
                break;
        }
    },

    /*=============================================
     * DASHBOARD
     *=============================================*/
    loadDashboard: async function(container) {
        const data = await api('GET', '/analytics/dashboard');
        if(!data) { container.innerHTML = this.getEmptyState("Unable to load Dashboard"); return; }
        
        const d = data.data;

        container.innerHTML = `
            <div class="row g-4 mb-4 fade-in">
                <!-- KPI Cards Row 1 -->
                <div class="col-md-3"><div class="card kpi-card p-3 d-flex flex-row align-items-center gap-3"><div class="kpi-icon primary"><i class="fas fa-users"></i></div><div><div class="text-muted small fw-bold text-uppercase">Total Students</div><div class="fs-4 fw-bold">${d.totalStudents}</div></div></div></div>
                <div class="col-md-3"><div class="card kpi-card success p-3 d-flex flex-row align-items-center gap-3"><div class="kpi-icon success"><i class="fas fa-star"></i></div><div><div class="text-muted small fw-bold text-uppercase">Avg CGPA</div><div class="fs-4 fw-bold">${d.avgCgpa}</div></div></div></div>
                <div class="col-md-3"><div class="card kpi-card info p-3 d-flex flex-row align-items-center gap-3"><div class="kpi-icon info" style="background:#e0f2fe; color:#0ea5e9;"><i class="fas fa-calendar-check"></i></div><div><div class="text-muted small fw-bold text-uppercase">Avg Attendance</div><div class="fs-4 fw-bold">${d.avgAttendance}%</div></div></div></div>
                <div class="col-md-3"><div class="card kpi-card warning p-3 d-flex flex-row align-items-center gap-3"><div class="kpi-icon warning"><i class="fas fa-code"></i></div><div><div class="text-muted small fw-bold text-uppercase">Avg Problems Solved</div><div class="fs-4 fw-bold">${d.avgProblemsSolved}</div></div></div></div>
                
                <!-- KPI Cards Row 2 -->
                <div class="col-md-3"><div class="card kpi-card danger p-3 d-flex flex-row align-items-center gap-3"><div class="kpi-icon danger"><i class="fas fa-exclamation-triangle"></i></div><div><div class="text-muted small fw-bold text-uppercase">At-Risk Students</div><div class="fs-4 fw-bold text-danger">${d.atRiskStudents}</div></div></div></div>
                <div class="col-md-3"><div class="card kpi-card success p-3 d-flex flex-row align-items-center gap-3"><div class="kpi-icon success"><i class="fas fa-medal"></i></div><div><div class="text-muted small fw-bold text-uppercase">High Performers</div><div class="fs-4 fw-bold">${d.highPerformers}</div></div></div></div>
                <div class="col-md-3"><div class="card kpi-card p-3 d-flex flex-row align-items-center gap-3" style="border-left-color: #8b5cf6;"><div class="kpi-icon" style="background:#ede9fe; color:#8b5cf6;"><i class="fas fa-arrow-trend-up"></i></div><div><div class="text-muted small fw-bold text-uppercase">Improving Students</div><div class="fs-4 fw-bold">${d.improvingStudents}</div></div></div></div>
                <div class="col-md-3"><div class="card kpi-card p-3 d-flex flex-row align-items-center gap-3" style="border-left-color: #14b8a6;"><div class="kpi-icon" style="background:#ccfbf1; color:#14b8a6;"><i class="fas fa-bolt"></i></div><div><div class="text-muted small fw-bold text-uppercase">Weekly Active</div><div class="fs-4 fw-bold">${d.weeklyActive}%</div></div></div></div>
            </div>
            
            <div class="row g-4 mb-4 fade-in">
                <div class="col-md-8">
                    <div class="card p-4 h-100 shadow-sm">
                        <div class="d-flex justify-content-between">
                            <h5 class="fw-bold mb-4">Academic Performance Trend</h5>
                        </div>
                        <div class="chart-container"><canvas id="dashChartCgpa"></canvas></div>
                    </div>
                </div>
                <div class="col-md-4">
                    <div class="card p-4 h-100 shadow-sm">
                        <h5 class="fw-bold mb-4">Risk Distribution</h5>
                        <div class="chart-container"><canvas id="dashChartRisk"></canvas></div>
                    </div>
                </div>
            </div>

            <div class="row g-4 mb-4 fade-in">
                <div class="col-md-6">
                    <div class="card p-4 h-100 shadow-sm">
                        <h5 class="fw-bold mb-4">Coding Growth (Monthly Solved)</h5>
                        <div class="chart-container"><canvas id="dashChartCoding"></canvas></div>
                    </div>
                </div>
                <div class="col-md-6">
                    <div class="card p-4 h-100 shadow-sm">
                        <h5 class="fw-bold mb-4">Class Comparison (Avg CGPA)</h5>
                        <div class="chart-container"><canvas id="dashChartClass"></canvas></div>
                    </div>
                </div>
            </div>
            
            <div class="row g-4 fade-in">
                <div class="col-md-7">
                    <div class="card p-4 shadow-sm h-100">
                        <div class="d-flex justify-content-between align-items-center mb-4">
                            <h5 class="fw-bold mb-0">Top Performers</h5>
                            <button class="btn btn-sm btn-outline-primary" onclick="app.navigate('leaderboard')">View All</button>
                        </div>
                        <div class="table-responsive">
                            <table class="table table-hover align-middle mb-0">
                                <thead>
                                    <tr><th>Rank</th><th>Student</th><th>Dept/Class</th><th>CGPA</th><th>LC Solved</th><th>Trend</th></tr>
                                </thead>
                                <tbody>
                                    ${d.topPerformers.map(p => `
                                    <tr>
                                        <td><span class="badge bg-dark">#${p.rank}</span></td>
                                        <td>
                                            <div class="d-flex align-items-center gap-3">
                                                <div class="avatar bg-primary shadow-sm">${p.name.charAt(0)}</div>
                                                <div class="fw-bold">${p.name}<br><small class="text-muted fw-normal">${p.regNo}</small></div>
                                            </div>
                                        </td>
                                        <td>${p.dept}</td>
                                        <td><span class="badge-custom badge-success">${p.cgpa}</span></td>
                                        <td>${p.solved}</td>
                                        <td>${this.renderTrendBadge(p.trend)}</td>
                                    </tr>`).join('')}
                                </tbody>
                            </table>
                        </div>
                    </div>
                </div>
                <div class="col-md-5">
                    <div class="card p-4 shadow-sm h-100 border-top border-danger border-4">
                        <div class="d-flex justify-content-between align-items-center mb-4">
                            <h5 class="fw-bold mb-0">Action Required</h5>
                            <button class="btn btn-sm btn-outline-danger" onclick="app.navigate('risk-analysis')">Analyze</button>
                        </div>
                        <div class="table-responsive">
                            <table class="table table-hover align-middle mb-0">
                                <thead>
                                    <tr><th>Student</th><th>Risk</th><th>Factor</th><th>Action</th></tr>
                                </thead>
                                <tbody>
                                    ${d.atRiskList.map(r => `
                                    <tr>
                                        <td><div class="fw-bold">${r.name}</div><small class="text-muted">${r.class}</small></td>
                                        <td><span class="badge-custom badge-danger">High</span></td>
                                        <td class="small text-danger">${r.factor}</td>
                                        <td><button class="btn btn-sm btn-light" onclick="app.viewStudent('${r.id}')"><i class="fas fa-eye"></i></button></td>
                                    </tr>`).join('')}
                                </tbody>
                            </table>
                        </div>
                    </div>
                </div>
            </div>
        `;

        this.initDashboardCharts(d.chartData);
    },

    renderTrendBadge: function(trend) {
        if(trend === 'UP') return '<span class="text-success"><i class="fas fa-arrow-up"></i></span>';
        if(trend === 'DOWN') return '<span class="text-danger"><i class="fas fa-arrow-down"></i></span>';
        return '<span class="text-muted"><i class="fas fa-arrow-right"></i></span>';
    },

    initDashboardCharts: function(data) {
        state.charts['cgpa'] = new Chart(document.getElementById('dashChartCgpa'), {
            type: 'line',
            data: {
                labels: data.cgpa.labels,
                datasets: [{
                    label: 'Avg CGPA',
                    data: data.cgpa.values,
                    borderColor: '#6366f1', backgroundColor: 'rgba(99, 102, 241, 0.1)', fill: true, tension: 0.4
                }]
            },
            options: { maintainAspectRatio: false, plugins: { legend: { display: false } } }
        });

        state.charts['risk'] = new Chart(document.getElementById('dashChartRisk'), {
            type: 'doughnut',
            data: {
                labels: ['High Performers', 'Average', 'At Risk'],
                datasets: [{
                    data: data.risk,
                    backgroundColor: ['#10b981', '#f59e0b', '#ef4444'], borderWidth: 0
                }]
            },
            options: { maintainAspectRatio: false, cutout: '75%', plugins: { legend: { position: 'bottom' } } }
        });

        state.charts['coding'] = new Chart(document.getElementById('dashChartCoding'), {
            type: 'bar',
            data: {
                labels: data.coding.labels,
                datasets: [{
                    label: 'Problems Solved',
                    data: data.coding.values,
                    backgroundColor: '#8b5cf6', borderRadius: 4
                }]
            },
            options: { maintainAspectRatio: false }
        });

        state.charts['class'] = new Chart(document.getElementById('dashChartClass'), {
            type: 'bar',
            data: {
                labels: data.classes.labels,
                datasets: [{
                    label: 'CGPA',
                    data: data.classes.values,
                    backgroundColor: '#14b8a6', borderRadius: 4
                }]
            },
            options: { indexAxis: 'y', maintainAspectRatio: false }
        });
    },

    /*=============================================
     * STUDENTS DIRECTORY
     *=============================================*/
    loadStudents: async function(container) {
        const data = await api('GET', '/students');
        if(!data) { container.innerHTML = this.getEmptyState("Unable to load Students"); return; }
        
        container.innerHTML = `
            <div class="card p-4 shadow-sm fade-in">
                <div class="d-flex justify-content-between align-items-center mb-4">
                    <h5 class="fw-bold mb-0">All Students</h5>
                    <button class="btn btn-primary shadow-sm" data-bs-toggle="modal" data-bs-target="#studentModal">
                        <i class="fas fa-plus me-1"></i> Add Student
                    </button>
                </div>
                
                <div class="row g-3 mb-4 bg-light p-3 rounded">
                    <div class="col-md-3"><select class="form-select"><option>All Departments</option><option>CSE</option><option>IT</option></select></div>
                    <div class="col-md-3"><select class="form-select"><option>All Classes</option><option>CSE-A</option><option>CSE-B</option></select></div>
                    <div class="col-md-3"><select class="form-select"><option>All Risk Levels</option><option>At Risk</option><option>High Performer</option></select></div>
                    <div class="col-md-3">
                        <div class="input-group">
                            <span class="input-group-text bg-white"><i class="fas fa-search text-muted"></i></span>
                            <input type="text" class="form-control" placeholder="Search...">
                        </div>
                    </div>
                </div>

                <div class="table-responsive">
                    <table class="table table-hover align-middle">
                        <thead>
                            <tr><th>Reg No</th><th>Student</th><th>Dept/Class</th><th>Sem</th><th>CGPA</th><th>Attendance</th><th>Coding</th><th>Risk</th><th>Trend</th><th>Actions</th></tr>
                        </thead>
                        <tbody>
                            ${data.data.map(s => `
                            <tr>
                                <td class="fw-semibold text-muted">${s.regNo}</td>
                                <td>
                                    <div class="d-flex align-items-center gap-3 cursor-pointer" onclick="app.viewStudentProfile('${s.id}')">
                                        <div class="avatar shadow-sm" style="background: ${this.getStringColor(s.name)}">${s.name.charAt(0)}</div>
                                        <div><div class="fw-bold text-dark">${s.name}</div><div class="small text-muted">${s.email}</div></div>
                                    </div>
                                </td>
                                <td>${s.dept} / ${s.class}</td>
                                <td>S${s.semester}</td>
                                <td><span class="badge-custom badge-${this.getCgpaColor(s.cgpa)}">${s.cgpa}</span></td>
                                <td>${s.attendance}%</td>
                                <td><span class="badge bg-light text-dark border"><i class="fas fa-code text-primary me-1"></i> ${s.solved}</span></td>
                                <td>${this.getRiskBadge(s.risk)}</td>
                                <td>${this.renderTrendBadge(s.trend)}</td>
                                <td>
                                    <div class="btn-group">
                                        <button class="btn btn-sm btn-light border" onclick="app.viewStudentProfile('${s.id}')"><i class="fas fa-eye text-primary"></i></button>
                                        <button class="btn btn-sm btn-light border"><i class="fas fa-edit text-muted"></i></button>
                                        <button class="btn btn-sm btn-light border text-danger" onclick="app.deleteStudent('${s.id}')"><i class="fas fa-trash"></i></button>
                                    </div>
                                </td>
                            </tr>`).join('')}
                        </tbody>
                    </table>
                </div>
            </div>
        `;
    },

    getStringColor: function(str) {
        let hash = 0;
        for (let i = 0; i < str.length; i++) { hash = str.charCodeAt(i) + ((hash << 5) - hash); }
        return `hsl(${hash % 360}, 70%, 50%)`;
    },
    getCgpaColor: function(cgpa) { return cgpa >= 8.5 ? 'success' : (cgpa >= 7.5 ? 'info' : (cgpa >= 6 ? 'warning' : 'danger')); },
    getRiskBadge: function(risk) {
        if(risk === 'HIGH') return '<span class="badge-custom badge-danger">High Risk</span>';
        if(risk === 'LOW') return '<span class="badge-custom badge-success">High Performer</span>';
        return '<span class="badge-custom badge-warning">Average</span>';
    },

    /*=============================================
     * STUDENT PROFILE (6-TABS)
     *=============================================*/
    viewStudentProfile: function(id) {
        const targetDiv = document.getElementById('section-student-profile');
        if(!targetDiv) return;
        
        // Hide others, show profile
        document.querySelectorAll('#pageContent > div').forEach(c => c.classList.add('d-none'));
        targetDiv.classList.remove('d-none');
        document.getElementById('pageTitle').innerHTML = `<a href="#" onclick="app.navigate('students')" class="text-decoration-none text-muted"><i class="fas fa-arrow-left me-2"></i>Students</a> / Profile`;
        
        this.showSkeleton(targetDiv);
        
        setTimeout(() => {
            const s = {
                id, name: 'Alice Johnson', regNo: 'REG101', dept: 'CSE', class: 'Year 3 - A',
                cgpa: 9.4, attendance: 98, solved: 450, risk: 'LOW', score: 87
            };
            
            targetDiv.innerHTML = `
                <div class="profile-header fade-in">
                    <div class="d-flex align-items-center gap-4">
                        <div class="avatar-lg shadow-sm" style="background: var(--primary)">${s.name.charAt(0)}</div>
                        <div>
                            <h3 class="fw-bold mb-1">${s.name}</h3>
                            <div class="text-muted mb-2">${s.regNo} &bull; ${s.dept} &bull; ${s.class}</div>
                            <div class="d-flex gap-2">
                                <span class="badge-custom badge-success">High Performer</span>
                                <span class="badge bg-light text-dark border"><i class="fas fa-arrow-up text-success me-1"></i> Top 5%</span>
                            </div>
                        </div>
                    </div>
                    <div class="d-flex align-items-center gap-4">
                        <div class="text-end me-4 d-none d-md-block">
                            <div class="row g-3">
                                <div class="col-6"><div class="text-muted small">CGPA</div><div class="fw-bold fs-5">${s.cgpa}</div></div>
                                <div class="col-6"><div class="text-muted small">Class Rank</div><div class="fw-bold fs-5">#2</div></div>
                                <div class="col-6"><div class="text-muted small">LC Solved</div><div class="fw-bold fs-5">${s.solved}</div></div>
                                <div class="col-6"><div class="text-muted small">Attendance</div><div class="fw-bold fs-5">${s.attendance}%</div></div>
                            </div>
                        </div>
                        <div class="score-circle">
                            <div class="score-value text-dark">${s.score}</div>
                            <div class="score-label">SPICAS Score</div>
                        </div>
                    </div>
                </div>

                <ul class="nav nav-pills mb-4 fade-in gap-2" id="profileTabs">
                    <li class="nav-item"><a class="nav-link active rounded-pill px-4" data-bs-toggle="tab" href="#tab-overview">Overview</a></li>
                    <li class="nav-item"><a class="nav-link rounded-pill px-4" data-bs-toggle="tab" href="#tab-academics">Academics</a></li>
                    <li class="nav-item"><a class="nav-link rounded-pill px-4" data-bs-toggle="tab" href="#tab-coding">Coding</a></li>
                    <li class="nav-item"><a class="nav-link rounded-pill px-4" data-bs-toggle="tab" href="#tab-activities">Activities</a></li>
                    <li class="nav-item"><a class="nav-link rounded-pill px-4" data-bs-toggle="tab" href="#tab-ml">ML Insights</a></li>
                </ul>

                <div class="tab-content fade-in">
                    <div class="tab-pane fade show active" id="tab-overview">
                        <div class="row g-4 mb-4">
                            <div class="col-md-6"><div class="card p-4 shadow-sm h-100"><h6 class="fw-bold mb-3">CGPA Trend</h6><div class="chart-container" style="height:250px"><canvas id="profCgpa"></canvas></div></div></div>
                            <div class="col-md-6"><div class="card p-4 shadow-sm h-100"><h6 class="fw-bold mb-3">Coding Growth</h6><div class="chart-container" style="height:250px"><canvas id="profCoding"></canvas></div></div></div>
                        </div>
                        <div class="row g-4">
                            <div class="col-md-6">
                                <div class="card p-4 shadow-sm h-100 border-top border-success border-4">
                                    <h6 class="fw-bold mb-3 text-success"><i class="fas fa-check-circle me-2"></i>Strengths</h6>
                                    <ul class="list-group list-group-flush">
                                        <li class="list-group-item px-0">Consistent Academic Performer (CGPA > 9.0)</li>
                                        <li class="list-group-item px-0">Excellent Data Structures Skills (Top 10% LeetCode)</li>
                                        <li class="list-group-item px-0">Perfect Attendance Record</li>
                                    </ul>
                                </div>
                            </div>
                            <div class="col-md-6">
                                <div class="card p-4 shadow-sm h-100 border-top border-warning border-4">
                                    <h6 class="fw-bold mb-3 text-warning"><i class="fas fa-exclamation-triangle me-2"></i>Areas to Improve</h6>
                                    <ul class="list-group list-group-flush">
                                        <li class="list-group-item px-0">Low participation in Hackathons</li>
                                        <li class="list-group-item px-0">Database Management Grades dipped slightly</li>
                                    </ul>
                                </div>
                            </div>
                        </div>
                    </div>
                    
                    <div class="tab-pane fade" id="tab-academics">
                        <div class="card p-4 shadow-sm">
                            <h5 class="fw-bold mb-4">Subject Grades (Semester 5)</h5>
                            <div class="table-responsive">
                                <table class="table align-middle">
                                    <thead><tr><th>Subject</th><th>Credits</th><th>Internal</th><th>External</th><th>Total</th><th>Grade</th></tr></thead>
                                    <tbody>
                                        <tr><td>Machine Learning</td><td>4</td><td>45/50</td><td>85/100</td><td>90</td><td><span class="badge bg-success">O</span></td></tr>
                                        <tr><td>Computer Networks</td><td>3</td><td>40/50</td><td>78/100</td><td>82</td><td><span class="badge bg-primary">A+</span></td></tr>
                                    </tbody>
                                </table>
                            </div>
                        </div>
                    </div>
                    
                    <div class="tab-pane fade" id="tab-coding">
                        <div class="row g-4">
                            <div class="col-md-4">
                                <div class="card p-4 shadow-sm text-center">
                                    <img src="https://upload.wikimedia.org/wikipedia/commons/1/19/LeetCode_logo_black.png" height="40" class="mb-3 mx-auto" style="object-fit:contain">
                                    <h5 class="fw-bold">alice_codes</h5>
                                    <div class="fs-2 fw-bold text-primary mt-2">450</div>
                                    <div class="text-muted small">Problems Solved</div>
                                    <div class="mt-4 text-start">
                                        <div class="small mb-1">Easy <span class="float-end fw-bold">200</span></div><div class="progress mb-2" style="height:6px"><div class="progress-bar bg-success" style="width: 44%"></div></div>
                                        <div class="small mb-1">Medium <span class="float-end fw-bold">200</span></div><div class="progress mb-2" style="height:6px"><div class="progress-bar bg-warning" style="width: 44%"></div></div>
                                        <div class="small mb-1">Hard <span class="float-end fw-bold">50</span></div><div class="progress" style="height:6px"><div class="progress-bar bg-danger" style="width: 12%"></div></div>
                                    </div>
                                </div>
                            </div>
                        </div>
                    </div>
                    
                    <div class="tab-pane fade" id="tab-activities">${this.getEmptyState("No Activities Logged")}</div>
                    <div class="tab-pane fade" id="tab-ml">${this.getEmptyState("ML Model crunching data...")}</div>
                </div>
            `;
            
            // Init charts inside profile
            new Chart(document.getElementById('profCgpa'), {
                type: 'line', data: { labels: ['S1','S2','S3','S4','S5'], datasets: [{label: 'CGPA', data:[8.8, 9.0, 9.1, 9.4, 9.4], borderColor: '#10b981', tension: 0.3}] }, options: {maintainAspectRatio:false}
            });
            new Chart(document.getElementById('profCoding'), {
                type: 'bar', data: { labels: ['Jan','Feb','Mar','Apr','May'], datasets: [{label: 'Solved', data:[20,45,30,80,120], backgroundColor: '#6366f1'}] }, options: {maintainAspectRatio:false}
            });
        }, 500);
    },

    /*=============================================
     * OTHER SECTIONS (Leaderboard, Risk, Insights, Admin)
     *=============================================*/
    
    loadLeaderboard: function(container) {
        container.innerHTML = `
            <div class="text-center mb-5 fade-in">
                <h3 class="fw-bold">Global Coding Leaderboard</h3>
                <p class="text-muted">Top performers across all platforms</p>
            </div>
            <div class="podium fade-in">
                <div class="podium-item podium-2">
                    <div class="podium-avatar bg-secondary d-flex align-items-center justify-content-center text-white fw-bold fs-3">B</div>
                    <div class="podium-rank">2</div>
                    <div class="fw-bold mt-2">Bob</div>
                </div>
                <div class="podium-item podium-1">
                    <div class="podium-avatar bg-warning d-flex align-items-center justify-content-center text-white fw-bold fs-3" style="width:80px;height:80px">A</div>
                    <div class="podium-rank">1</div>
                    <div class="fw-bold mt-2">Alice</div>
                </div>
                <div class="podium-item podium-3">
                    <div class="podium-avatar d-flex align-items-center justify-content-center text-white fw-bold fs-3" style="background:#d97706">C</div>
                    <div class="podium-rank">3</div>
                    <div class="fw-bold mt-2">Charlie</div>
                </div>
            </div>
            <div class="card p-4 shadow-sm fade-in">
                ${this.getEmptyState("Leaderboard table loading...")}
            </div>
        `;
    },

    loadRiskAnalysis: function(container) {
        container.innerHTML = `
            <h4 class="fw-bold mb-4">Risk Analysis</h4>
            <div class="row g-4 mb-4">
                <div class="col-md-4"><div class="card p-4 bg-danger text-white h-100"><h3>84</h3><p class="mb-0">High Risk Students</p></div></div>
                <div class="col-md-4"><div class="card p-4 bg-warning text-dark h-100"><h3>142</h3><p class="mb-0">Borderline Students</p></div></div>
                <div class="col-md-4"><div class="card p-4 bg-white border border-danger h-100"><h5 class="text-danger"><i class="fas fa-exclamation-circle"></i> Top Risk Factor</h5><p class="fw-bold fs-5">Low Attendance</p></div></div>
            </div>
            <div class="card p-4 shadow-sm">
                ${this.getEmptyState("Risk details table rendering...")}
            </div>
        `;
    },

    loadMLInsights: function(container) {
        container.innerHTML = `
            <div class="bg-primary text-white p-5 rounded-3 mb-4 shadow fade-in">
                <div class="row align-items-center">
                    <div class="col-md-8">
                        <h2 class="fw-bold mb-3"><i class="fas fa-brain me-3"></i>AI Performance Insights</h2>
                        <p class="fs-5 opacity-75">SPICAS Intelligence Engine uses predictive modeling to identify trends, forecast outcomes, and generate personalized recommendations.</p>
                    </div>
                    <div class="col-md-4 text-center">
                        <i class="fas fa-robot" style="font-size: 8rem; opacity: 0.2;"></i>
                    </div>
                </div>
            </div>
            ${this.getEmptyState("Cohort Insights Generating...")}
        `;
    },

    loadReports: function(container) {
        container.innerHTML = `
            <h4 class="fw-bold mb-4">Reports & Export</h4>
            <div class="row g-4 fade-in">
                ${['Academic Report', 'Placement Readiness', 'Coding Assessment', 'Risk Summary'].map(r => `
                <div class="col-md-3">
                    <div class="card p-4 text-center shadow-sm hover-elevate cursor-pointer">
                        <i class="fas fa-file-pdf fs-1 text-danger mb-3"></i>
                        <h6 class="fw-bold">${r}</h6>
                        <button class="btn btn-sm btn-outline-primary mt-2">Generate PDF</button>
                    </div>
                </div>`).join('')}
            </div>
        `;
    },
    
    loadUserManagement: function(container) {
        if(state.user.role !== 'ADMIN') { container.innerHTML = this.getEmptyState("Access Denied"); return; }
        container.innerHTML = `
            <div class="card p-4 shadow-sm fade-in">
                <div class="d-flex justify-content-between mb-4">
                    <h5 class="fw-bold">System Users</h5>
                    <button class="btn btn-primary"><i class="fas fa-user-plus"></i> Add User</button>
                </div>
                ${this.getEmptyState("User records...")}
            </div>
        `;
    },
    
    loadAuditLogs: function(container) { container.innerHTML = this.getEmptyState("System Audit Logs"); },
    loadSyncPage: function(container) { container.innerHTML = this.getEmptyState("Platform Synchronization Status"); },

    /*=============================================
     * MODALS & UTILS
     *=============================================*/
    openSearch: function() {
        document.getElementById('searchModal').classList.add('active');
        document.getElementById('searchInput').focus();
    },
    closeSearch: function() {
        document.getElementById('searchModal').classList.remove('active');
        document.getElementById('searchInput').value = '';
        document.getElementById('searchResults').innerHTML = '<div class="text-center text-muted p-4"><i class="fas fa-search fs-1 mb-3 opacity-50"></i><p>Start typing to search...</p></div>';
    },
    handleSearch: function(q) {
        const res = document.getElementById('searchResults');
        if(q.length < 2) return;
        res.innerHTML = `
            <div class="list-group list-group-flush fade-in">
                <a href="#" class="list-group-item list-group-item-action py-3" onclick="app.closeSearch(); app.viewStudentProfile('1')">
                    <div class="d-flex w-100 justify-content-between">
                        <h6 class="mb-1 fw-bold"><i class="fas fa-user me-2 text-primary"></i>Alice Johnson</h6>
                        <small>REG101</small>
                    </div>
                    <p class="mb-1 text-muted small">CSE - Year 3</p>
                </a>
            </div>
        `;
    },

    showNotifications: function() {
        const list = document.getElementById('notificationList');
        list.innerHTML = `
            <li><h6 class="dropdown-header">Notifications</h6></li>
            <li><a class="dropdown-item py-2" href="#"><div class="small text-muted mb-1">2 mins ago</div><div class="fw-bold small">Sync Completed</div><div>LeetCode records updated</div></a></li>
            <li><hr class="dropdown-divider"></li>
            <li><a class="dropdown-item text-center text-primary small" href="#">Mark all as read</a></li>
        `;
    },
    
    logout: function() {
        localStorage.removeItem('demo_user');
        window.location.href = '/login.html';
    }
};

// Mock Data Providers
function getMockDashboard() {
    return {
        success: true,
        data: {
            totalStudents: 1248, avgCgpa: 7.84, avgAttendance: 88, avgProblemsSolved: 142,
            atRiskStudents: 84, highPerformers: 350, improvingStudents: 215, weeklyActive: 78,
            topPerformers: [
                { rank: 1, name: 'Alice Johnson', regNo: 'REG101', dept: 'CSE', cgpa: 9.8, solved: 850, trend: 'UP' },
                { rank: 2, name: 'Bob Smith', regNo: 'REG102', dept: 'ECE', cgpa: 9.6, solved: 780, trend: 'FLAT' },
                { rank: 3, name: 'Charlie Davis', regNo: 'REG103', dept: 'IT', cgpa: 9.5, solved: 640, trend: 'UP' }
            ],
            atRiskList: [
                { id: '1', name: 'John Doe', class: 'CSE-C', factor: 'Attendance < 60%' },
                { id: '2', name: 'Jane Smith', class: 'MECH-A', factor: '3 Backlogs' }
            ],
            chartData: {
                cgpa: { labels: ['Sem 1', 'Sem 2', 'Sem 3', 'Sem 4', 'Sem 5', 'Sem 6'], values: [7.2, 7.4, 7.3, 7.6, 7.8, 7.84] },
                risk: [350, 814, 84],
                coding: { labels: ['Jan','Feb','Mar','Apr','May'], values: [5000, 7200, 8100, 10500, 12000] },
                classes: { labels: ['CSE-A','CSE-B','ECE-A','IT-A'], values: [8.2, 7.9, 7.5, 7.8] }
            }
        }
    };
}

function getMockStudents() {
    return {
        success: true,
        data: [
            { id: '1', name: 'Alice Johnson', regNo: 'REG101', email: 'alice@email.com', dept: 'CSE', class: 'A', semester: 6, cgpa: 9.4, attendance: 98, solved: 450, risk: 'LOW', trend: 'UP' },
            { id: '2', name: 'Bob Smith', regNo: 'REG102', email: 'bob@email.com', dept: 'ECE', class: 'B', semester: 6, cgpa: 7.8, attendance: 85, solved: 120, risk: 'MEDIUM', trend: 'FLAT' },
            { id: '3', name: 'Charlie Davis', regNo: 'REG103', email: 'charlie@email.com', dept: 'IT', class: 'A', semester: 4, cgpa: 5.8, attendance: 65, solved: 20, risk: 'HIGH', trend: 'DOWN' }
        ]
    };
}

// Global initialization
document.addEventListener('DOMContentLoaded', () => app.init());
