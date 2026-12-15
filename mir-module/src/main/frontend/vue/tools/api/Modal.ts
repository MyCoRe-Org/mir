export const toggleModal = (
  element: HTMLElement | null,
  action: 'show' | 'hide'
) => {
  if (element) {
    $(element).modal(action);
  }
};
