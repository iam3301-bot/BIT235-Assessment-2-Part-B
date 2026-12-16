// Browser checks give immediate feedback. The service repeats required-field validation.
for (const field of document.querySelectorAll('input[required], textarea[required]')) {
  const check = () => field.setCustomValidity(
    field.value.length && !field.value.trim() ? 'Enter text other than spaces.' : ''
  );
  field.addEventListener('input', check);
  check();
}

// A dialog shows the exact record and keeps Cancel as the safe default.
for (const form of document.querySelectorAll('form[data-confirm]')) {
  form.addEventListener('submit', event => {
    event.preventDefault();
    const dialog = document.createElement('dialog');
    dialog.setAttribute('aria-labelledby', 'prompt-title');
    dialog.innerHTML = '<h2 id="prompt-title"></h2><p></p><div class="actions"><button type="button" autofocus>Cancel</button><button type="button"></button></div>';
    dialog.querySelector('h2').textContent = form.dataset.confirm;
    const removing = Boolean(form.dataset.label);
    dialog.querySelector('p').textContent = removing
      ? form.dataset.label + ' — this cannot be undone.'
      : 'The changes will be visible to all readers.';
    const [cancel, accept] = dialog.querySelectorAll('button');
    accept.textContent = removing ? 'Confirm delete' : 'Confirm save';
    if (removing) accept.className = 'danger';
    cancel.className = 'quiet';
    cancel.onclick = () => dialog.close();
    accept.onclick = () => {
      dialog.close();
      if (form.reportValidity()) HTMLFormElement.prototype.submit.call(form);
    };
    dialog.onclose = () => dialog.remove();
    document.body.append(dialog);
    dialog.showModal();
  });
}

for (const link of document.querySelectorAll('nav a')) {
  const path = location.pathname;
  if (path === link.pathname || path.startsWith(link.pathname + '/')) {
    link.classList.add('current');
    link.setAttribute('aria-current','page');
  }
}
