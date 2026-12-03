package com.imayankkumar.roadmap.lazylateinit

// Post section: "Which one should you pick?"
// https://imayankkumar.com/blog/kotlin-lazy-vs-lateinit/#which-one-should-you-pick
//
// A Fragment outlives its view. This is a plain-JVM model of that lifecycle, so the trap
// can run in a test without Android: each onCreateView() makes a new View.

class View(val id: Int) {
    var text: String = ""
}

class CartFragment {
    private var currentView: View? = null
    private var viewsCreated = 0

    fun requireView(): View = currentView ?: error("Fragment has no view")

    fun onCreateView(): View {
        viewsCreated++
        return View(viewsCreated).also { currentView = it }
    }

    fun onDestroyView() {
        currentView = null
    }

    // Almost right: keeps the first view forever.
    val totalText by lazy { requireView() }

    // Right: follow the view's lifecycle.
    private var _binding: View? = null
    val binding get() = _binding!!

    fun onViewCreated(view: View) {
        _binding = view
    }

    fun clearBinding() {
        _binding = null
    }

    fun hasBinding(): Boolean = _binding != null
}

// Open the screen, leave it, come back. Returns the view ids each approach points at.
fun openLeaveAndComeBack(): Pair<Int, Int> {
    val fragment = CartFragment()

    fragment.onViewCreated(fragment.onCreateView())
    fragment.totalText.text = "Total: 10"

    fragment.onDestroyView() // the user opens another screen
    fragment.clearBinding()

    val newView = fragment.onCreateView() // the user comes back
    fragment.onViewCreated(newView)

    return fragment.totalText.id to fragment.binding.id
}
